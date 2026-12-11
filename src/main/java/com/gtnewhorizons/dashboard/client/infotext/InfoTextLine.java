package com.gtnewhorizons.dashboard.client.infotext;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import net.minecraft.util.EnumChatFormatting;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * One Info Text line, read once into pieces: plain text, and the parts in { } that are filled in when drawn. A
 * backslash before a brace keeps it as text.
 */
@SideOnly(Side.CLIENT)
final class InfoTextLine {

    static final String BROKEN = "{?}";

    private final List<Piece> pieces;
    /** Lines with an if are hidden while it leaves them empty. Lines typed empty stay, as spacers. */
    private final boolean hasIf;

    private InfoTextLine(List<Piece> pieces, boolean hasIf) {
        this.pieces = pieces;
        this.hasIf = hasIf;
    }

    static InfoTextLine read(String line) {
        List<Piece> pieces = new ArrayList<>();
        Deque<IfPiece> openIfs = new ArrayDeque<>();
        boolean hasIf = false;
        StringBuilder text = new StringBuilder();
        int index = 0;
        while (index < line.length()) {
            char current = line.charAt(index);
            if (current == '\\' && index + 1 < line.length() && isBrace(line.charAt(index + 1))) {
                text.append(line.charAt(index + 1));
                index += 2;
            } else if (current == '{') {
                List<Piece> target = openIfs.isEmpty() ? pieces : openIfs.peek().current;
                addText(target, text);
                int end = line.indexOf('}', index + 1);
                String part = end < 0 ? null
                    : line.substring(index + 1, end)
                        .trim();
                index = end < 0 ? line.length() : end + 1;
                if (part != null && startsWithWord(part, "if")) {
                    IfPiece block = new IfPiece();
                    block.addBranch(part.substring(2));
                    target.add(block);
                    openIfs.push(block);
                    hasIf = true;
                } else if (part != null && startsWithWord(part, "else_if")) {
                    if (openIfs.isEmpty() || openIfs.peek().otherwise != null) {
                        target.add(brokenPiece());
                    } else {
                        openIfs.peek()
                            .addBranch(part.substring(7));
                    }
                } else if ("else".equals(part)) {
                    if (openIfs.isEmpty() || openIfs.peek().otherwise != null) {
                        target.add(brokenPiece());
                    } else {
                        openIfs.peek()
                            .startOtherwise();
                    }
                } else if ("end_if".equals(part)) {
                    if (openIfs.isEmpty()) {
                        target.add(brokenPiece());
                    } else {
                        openIfs.pop();
                    }
                } else {
                    target.add(readPart(part));
                }
            } else {
                text.append(current);
                index++;
            }
        }
        addText(openIfs.isEmpty() ? pieces : openIfs.peek().current, text);
        // Never closed
        for (IfPiece block : openIfs) {
            block.broken = true;
        }
        return new InfoTextLine(pieces, hasIf);
    }

    /** Like "if y < 40": the word, then a space or the end. */
    private static boolean startsWithWord(String part, String word) {
        return part.startsWith(word) && (part.length() == word.length() || part.charAt(word.length()) == ' ');
    }

    private static Piece brokenPiece() {
        return (out, tick) -> out.append(BROKEN);
    }

    private static boolean isBrace(char character) {
        return character == '{' || character == '}';
    }

    private static void addText(List<Piece> pieces, StringBuilder text) {
        if (text.length() > 0) {
            String finished = text.toString();
            pieces.add((out, tick) -> out.append(finished));
            text.setLength(0);
        }
    }

    /**
     * Null when the part was never closed. A plain tag goes straight to its value, anything else is maths or a check.
     */
    private static Piece readPart(String part) {
        if (part == null) {
            return brokenPiece();
        }
        InfoTag tag = InfoTags.find(part);
        if (tag != null) {
            return (out, tick) -> appendValue(out, tag.getValue(tick));
        }
        InfoTextExpression expression = InfoTextExpression.read(part);
        if (expression.isBroken()) {
            return brokenPiece();
        }
        return (out, tick) -> appendValue(out, expression.evaluate(tick));
    }

    private static void appendValue(StringBuilder out, Object value) {
        String text = InfoTextExpression.toText(value);
        out.append(text != null ? text : BROKEN);
    }

    /** The line as it is drawn right now, or null while an if leaves it empty. */
    String getText() {
        int tick = InfoTags.getTick();
        StringBuilder out = new StringBuilder();
        appendAll(pieces, out, tick);
        String text = out.toString();
        return hasIf && EnumChatFormatting.getTextWithoutFormattingCodes(text)
            .isEmpty() ? null : text;
    }

    private static void appendAll(List<Piece> pieces, StringBuilder out, int tick) {
        for (Piece piece : pieces) {
            piece.appendTo(out, tick);
        }
    }

    private interface Piece {

        void appendTo(StringBuilder out, int tick);
    }

    /** An {if} block with its {else_if} and {else} parts. Shows the first part whose check is true. */
    private static final class IfPiece implements Piece {

        private final List<InfoTextExpression> checks = new ArrayList<>();
        private final List<List<Piece>> branches = new ArrayList<>();
        private List<Piece> otherwise;
        private List<Piece> current;
        private boolean broken;

        private void addBranch(String check) {
            InfoTextExpression expression = InfoTextExpression.read(check);
            broken |= expression.isBroken();
            checks.add(expression);
            current = new ArrayList<>();
            branches.add(current);
        }

        private void startOtherwise() {
            otherwise = new ArrayList<>();
            current = otherwise;
        }

        @Override
        public void appendTo(StringBuilder out, int tick) {
            if (broken) {
                out.append(BROKEN);
                return;
            }
            for (int i = 0; i < checks.size(); i++) {
                Object result = checks.get(i)
                    .evaluate(tick);
                if (!(result instanceof Boolean)) {
                    out.append(BROKEN);
                    return;
                }
                if ((Boolean) result) {
                    appendAll(branches.get(i), out, tick);
                    return;
                }
            }
            if (otherwise != null) {
                appendAll(otherwise, out, tick);
            }
        }
    }
}
