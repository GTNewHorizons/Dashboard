package com.gtnewhorizons.dashboard.client.infotext;

import java.util.Arrays;
import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Which kind of text each character of a line is, for coloring it in the editor. Reads each part in { } with the same
 * rules as the line itself, so a part only gets its colors when it would really work.
 */
@SideOnly(Side.CLIENT)
public final class InfoTextHighlight {

    public enum Kind {
        TEXT,
        SYMBOL,
        TAG,
        KEYWORD,
        NUMBER,
        QUOTED,
        FORMAT,
        ICON,
        MISTAKE
    }

    private InfoTextHighlight() {}

    /** One kind per character of the text. Works on a whole line or one row of the Expanded view. */
    public static Kind[] getKinds(String text) {
        Kind[] kinds = new Kind[text.length()];
        Arrays.fill(kinds, Kind.TEXT);
        int index = 0;
        while (index < text.length()) {
            char current = text.charAt(index);
            if (current == '\\' && index + 1 < text.length() && InfoTextLine.isBrace(text.charAt(index + 1))) {
                index += 2;
            } else if (current == '{') {
                int end = text.indexOf('}', index + 1);
                if (end < 0) {
                    Arrays.fill(kinds, index, text.length(), Kind.MISTAKE);
                    break;
                }
                markPart(kinds, text, index, end);
                index = end + 1;
            } else {
                index++;
            }
        }
        return kinds;
    }

    /** The part from its { at open to its } at close. */
    private static void markPart(Kind[] kinds, String text, int open, int close) {
        String inside = text.substring(open + 1, close);
        String part = inside.trim();
        if (InfoTextLine.findMistake(part) != null) {
            Arrays.fill(kinds, open, close + 1, Kind.MISTAKE);
            return;
        }
        kinds[open] = Kind.SYMBOL;
        kinds[close] = Kind.SYMBOL;
        int partStart = open + 1 + inside.indexOf(part);
        if (InfoTextLine.startsWithWord(part, "if") || InfoTextLine.startsWithWord(part, "else_if")) {
            int wordEnd = part.indexOf(' ') < 0 ? part.length() : part.indexOf(' ');
            Arrays.fill(kinds, partStart, partStart + wordEnd, Kind.KEYWORD);
            markExpression(kinds, part.substring(wordEnd), partStart + wordEnd);
        } else if ("else".equals(part) || "end_if".equals(part)) {
            Arrays.fill(kinds, partStart, partStart + part.length(), Kind.KEYWORD);
        } else if (part.startsWith("icon:")) {
            Arrays.fill(kinds, partStart, partStart + part.length(), Kind.ICON);
        } else if (InfoTextColors.read(part) != null) {
            Arrays.fill(kinds, partStart, partStart + part.length(), Kind.TAG);
        } else {
            int formatStart = InfoTextFormat.findStart(part);
            String expression = formatStart < 0 ? part : part.substring(0, formatStart);
            markExpression(kinds, expression, partStart);
            if (formatStart >= 0) {
                Arrays.fill(kinds, partStart + formatStart, partStart + part.length(), Kind.FORMAT);
            }
        }
    }

    /** Colors each token of maths or a check, found again in order since spaces between them are skipped. */
    private static void markExpression(Kind[] kinds, String expression, int start) {
        List<String> tokens = InfoTextExpression.tokenize(expression);
        int searchFrom = 0;
        for (String token : tokens) {
            int tokenStart = expression.indexOf(token, searchFrom);
            Arrays.fill(kinds, start + tokenStart, start + tokenStart + token.length(), getKind(token));
            searchFrom = tokenStart + token.length();
        }
    }

    private static Kind getKind(String token) {
        char first = token.charAt(0);
        if (first == '"') {
            return Kind.QUOTED;
        }
        if (Character.isDigit(first) || first == '.') {
            return Kind.NUMBER;
        }
        if (Character.isLetter(first) || first == '_') {
            return switch (token) {
                case "and", "or", "not", "true", "false" -> Kind.KEYWORD;
                default -> Kind.TAG;
            };
        }
        return Kind.SYMBOL;
    }
}
