package com.gtnewhorizons.dashboard.client.infotext;

import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Maths and checks. Read once into a tree, which only fills in the tag values when drawn. Null means it can not be
 * worked out right now, like a tag outside a world or dividing by zero, and shows as {?}.
 */
@SideOnly(Side.CLIENT)
final class InfoTextExpression {

    private final Node root;
    private final InfoTextMistake mistake;

    private InfoTextExpression(Node root, InfoTextMistake mistake) {
        this.root = root;
        this.mistake = mistake;
    }

    static InfoTextExpression read(String text) {
        try {
            Reader reader = new Reader(tokenize(text));
            Node root = reader.readOr();
            if (!reader.isDone()) {
                throw new ReadException("unexpected", reader.peek());
            }
            return new InfoTextExpression(root, null);
        } catch (ReadException e) {
            return new InfoTextExpression(null, e.mistake);
        }
    }

    boolean isBroken() {
        return mistake != null;
    }

    InfoTextMistake getMistake() {
        return mistake;
    }

    /** False for maths, numbers and text. A lone tag might give bool, so it only shows when drawn. */
    boolean canBeCheck() {
        return root instanceof CheckNode || root instanceof TagNode;
    }

    /** Null while it can not be worked out. */
    Object evaluate(int tick) {
        return root != null ? root.evaluate(tick) : null;
    }

    /** Throws a ReadException for text that can not be cut into tokens. */
    static List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        int index = 0;
        while (index < text.length()) {
            char current = text.charAt(index);
            if (Character.isWhitespace(current)) {
                index++;
            } else if (current == '"') {
                int end = text.indexOf('"', index + 1);
                if (end < 0) {
                    throw new ReadException("unclosed_text");
                }
                tokens.add(text.substring(index, end + 1));
                index = end + 1;
            } else if (Character.isDigit(current) || current == '.') {
                int end = index;
                while (end < text.length() && (Character.isDigit(text.charAt(end)) || text.charAt(end) == '.')) {
                    end++;
                }
                tokens.add(text.substring(index, end));
                index = end;
            } else if (Character.isLetter(current) || current == '_') {
                int end = index;
                while (end < text.length() && isNameChar(text.charAt(end))) {
                    end++;
                }
                tokens.add(text.substring(index, end));
                index = end;
            } else if ("<>!=".indexOf(current) >= 0 && index + 1 < text.length() && text.charAt(index + 1) == '=') {
                tokens.add(text.substring(index, index + 2));
                index += 2;
            } else if ("+-*/%()<>,".indexOf(current) >= 0) {
                tokens.add(String.valueOf(current));
                index++;
            } else if (current == '{' || current == '}') {
                throw new ReadException("inner_braces");
            } else {
                throw new ReadException("unexpected", String.valueOf(current));
            }
        }
        return tokens;
    }

    private static boolean isNameChar(char character) {
        return Character.isLetterOrDigit(character) || character == '_' || character == ':';
    }

    /** Reads the tokens from the loosest rule (or) down to single values, so * goes before + and so on. */
    private static final class Reader {

        private final List<String> tokens;
        private int position;

        private Reader(List<String> tokens) {
            this.tokens = tokens;
        }

        private boolean isDone() {
            return position >= tokens.size();
        }

        private String peek() {
            return isDone() ? null : tokens.get(position);
        }

        private boolean accept(String token) {
            if (token.equals(peek())) {
                position++;
                return true;
            }
            return false;
        }

        private String next() {
            if (isDone()) {
                throw new ReadException("ends_early");
            }
            return tokens.get(position++);
        }

        private Node readOr() {
            Node left = readAnd();
            while (accept("or")) {
                Node first = left;
                Node second = readAnd();
                left = (CheckNode) tick -> {
                    Object value = first.evaluate(tick);
                    if (Boolean.TRUE.equals(value)) {
                        return true;
                    }
                    Object other = second.evaluate(tick);
                    return value instanceof Boolean && other instanceof Boolean ? other : null;
                };
            }
            return left;
        }

        private Node readAnd() {
            Node left = readNot();
            while (accept("and")) {
                Node first = left;
                Node second = readNot();
                left = (CheckNode) tick -> {
                    Object value = first.evaluate(tick);
                    if (Boolean.FALSE.equals(value)) {
                        return false;
                    }
                    Object other = second.evaluate(tick);
                    return value instanceof Boolean && other instanceof Boolean ? other : null;
                };
            }
            return left;
        }

        private Node readNot() {
            if (accept("not")) {
                Node inner = readNot();
                return (CheckNode) tick -> {
                    Object value = inner.evaluate(tick);
                    return value instanceof Boolean ? !(Boolean) value : null;
                };
            }
            return readComparison();
        }

        private Node readComparison() {
            Node left = readSum();
            String operator = peek();
            if (operator == null || !isComparison(operator)) {
                return left;
            }
            position++;
            Node right = readSum();
            return (CheckNode) tick -> compare(operator, left.evaluate(tick), right.evaluate(tick));
        }

        private Node readSum() {
            Node left = readProduct();
            while ("+".equals(peek()) || "-".equals(peek())) {
                left = maths(next(), left, readProduct());
            }
            return left;
        }

        private Node readProduct() {
            Node left = readUnary();
            while ("*".equals(peek()) || "/".equals(peek()) || "%".equals(peek())) {
                left = maths(next(), left, readUnary());
            }
            return left;
        }

        private Node readUnary() {
            if (accept("-")) {
                Node inner = readUnary();
                return tick -> {
                    Double value = asNumber(inner.evaluate(tick));
                    return value != null ? -value : null;
                };
            }
            return readValue();
        }

        private Node readValue() {
            String token = next();
            if (token.equals("(")) {
                Node inner = readOr();
                if (!accept(")")) {
                    throw new ReadException("missing_bracket");
                }
                return inner;
            }
            if (token.startsWith("\"")) {
                String text = token.substring(1, token.length() - 1);
                return tick -> text;
            }
            if (Character.isDigit(token.charAt(0)) || token.charAt(0) == '.') {
                try {
                    Double number = Double.parseDouble(token);
                    return tick -> number;
                } catch (NumberFormatException e) {
                    throw new ReadException("not_a_number", token);
                }
            }
            if (token.equals("true") || token.equals("false")) {
                Boolean value = Boolean.valueOf(token);
                return (CheckNode) tick -> value;
            }
            if (isBiggestOrSmallest(token) && accept("(")) {
                return readBiggestOrSmallest(token);
            }
            if (Character.isLetter(token.charAt(0)) || token.charAt(0) == '_') {
                InfoTag tag = InfoTags.find(token);
                if (tag == null) {
                    throw new ReadException("unknown_tag", token);
                }
                return (TagNode) tag::getValue;
            }
            throw new ReadException("unexpected", token);
        }

        /** Only when a ( follows the name, so a tag called max or min still reads as a tag. */
        private Node readBiggestOrSmallest(String name) {
            List<Node> values = new ArrayList<>();
            do {
                values.add(readOr());
            } while (accept(","));
            if (!accept(")")) {
                throw new ReadException("missing_bracket");
            }
            if (values.size() < 2) {
                throw new ReadException("needs_two_values", name);
            }
            boolean biggest = name.equals("max");
            return tick -> {
                Double result = null;
                for (Node value : values) {
                    Double number = asNumber(value.evaluate(tick));
                    if (number == null) {
                        return null;
                    }
                    if (result == null || (biggest ? number > result : number < result)) {
                        result = number;
                    }
                }
                return result;
            };
        }
    }

    private static boolean isBiggestOrSmallest(String token) {
        return token.equals("max") || token.equals("min");
    }

    private static boolean isComparison(String token) {
        return switch (token) {
            case "<", ">", "<=", ">=", "==", "!=" -> true;
            default -> false;
        };
    }

    private static Node maths(String operator, Node left, Node right) {
        return tick -> {
            Double first = asNumber(left.evaluate(tick));
            Double second = asNumber(right.evaluate(tick));
            if (first == null || second == null) {
                return null;
            }
            return switch (operator) {
                case "+" -> first + second;
                case "-" -> first - second;
                case "*" -> first * second;
                case "/" -> second == 0 ? null : first / second;
                default -> second == 0 ? null : first % second;
            };
        };
    }

    private static Object compare(String operator, Object left, Object right) {
        if (left == null || right == null) {
            return null;
        }
        Double first = asNumber(left);
        Double second = asNumber(right);
        if (operator.equals("==") || operator.equals("!=")) {
            boolean equal = first != null && second != null ? first.doubleValue() == second.doubleValue()
                : left.toString()
                    .equals(right.toString());
            return equal == operator.equals("==");
        }
        if (first == null || second == null) {
            return null;
        }
        return switch (operator) {
            case "<" -> first < second;
            case ">" -> first > second;
            case "<=" -> first <= second;
            default -> first >= second;
        };
    }

    /** Null for anything that is not a number. */
    private static Double asNumber(Object value) {
        return value instanceof Number ? ((Number) value).doubleValue() : null;
    }

    private interface Node {

        Object evaluate(int tick);
    }

    private interface CheckNode extends Node {
    }

    private interface TagNode extends Node {
    }

    private static final class ReadException extends RuntimeException {

        private final InfoTextMistake mistake;

        private ReadException(String key) {
            this(key, "");
        }

        private ReadException(String key, String detail) {
            super(key, null, false, false);
            mistake = new InfoTextMistake(key, detail);
        }
    }
}
