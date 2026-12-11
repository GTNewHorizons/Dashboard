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
    private static final String MARKED_BROKEN = EnumChatFormatting.RED + BROKEN + EnumChatFormatting.RESET;

    private final List<Piece> pieces;
    private final List<InfoTextMistake> mistakes;
    /** Lines with an if are hidden while it leaves them empty. Lines typed empty stay, as spacers. */
    private final boolean hasIf;

    private InfoTextLine(List<Piece> pieces, List<InfoTextMistake> mistakes, boolean hasIf) {
        this.pieces = pieces;
        this.mistakes = mistakes;
        this.hasIf = hasIf;
    }

    static InfoTextLine read(String line) {
        List<Piece> pieces = new ArrayList<>();
        List<InfoTextMistake> mistakes = new ArrayList<>();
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
                    block.addBranch(part.substring(2), mistakes);
                    target.add(block);
                    openIfs.push(block);
                    hasIf = true;
                } else if (part != null && (startsWithWord(part, "else_if") || "else".equals(part))) {
                    String mistake = openIfs.isEmpty() ? "else_without_if"
                        : openIfs.peek().otherwise != null ? "after_else" : null;
                    if (mistake != null) {
                        target.add(brokenPiece(mistakes, mistake));
                    } else if ("else".equals(part)) {
                        openIfs.peek()
                            .startOtherwise();
                    } else {
                        openIfs.peek()
                            .addBranch(part.substring(7), mistakes);
                    }
                } else if ("end_if".equals(part)) {
                    if (openIfs.isEmpty()) {
                        target.add(brokenPiece(mistakes, "end_if_without_if"));
                    } else {
                        openIfs.pop();
                    }
                } else {
                    target.add(readPart(part, mistakes));
                }
            } else {
                text.append(current);
                index++;
            }
        }
        addText(openIfs.isEmpty() ? pieces : openIfs.peek().current, text);
        if (!openIfs.isEmpty()) {
            mistakes.add(new InfoTextMistake("unclosed_if"));
        }
        for (IfPiece block : openIfs) {
            block.broken = true;
        }
        return new InfoTextLine(pieces, mistakes, hasIf);
    }

    /** Like "if y < 40": the word, then a space or the end. */
    private static boolean startsWithWord(String part, String word) {
        return part.startsWith(word) && (part.length() == word.length() || part.charAt(word.length()) == ' ');
    }

    private static Piece brokenPiece(List<InfoTextMistake> mistakes, InfoTextMistake mistake) {
        mistakes.add(mistake);
        return (out, tick, markMistakes) -> out.append(getBroken(markMistakes));
    }

    private static Piece brokenPiece(List<InfoTextMistake> mistakes, String key) {
        return brokenPiece(mistakes, new InfoTextMistake(key));
    }

    private static String getBroken(boolean markMistakes) {
        return markMistakes ? MARKED_BROKEN : BROKEN;
    }

    private static boolean isBrace(char character) {
        return character == '{' || character == '}';
    }

    private static void addText(List<Piece> pieces, StringBuilder text) {
        if (text.length() > 0) {
            String finished = text.toString();
            pieces.add((out, tick, markMistakes) -> out.append(finished));
            text.setLength(0);
        }
    }

    /**
     * Null when the part was never closed. A plain tag goes straight to its value, anything else is maths or a check.
     */
    private static Piece readPart(String part, List<InfoTextMistake> mistakes) {
        if (part == null) {
            return brokenPiece(mistakes, "unclosed_part");
        }
        InfoTextFormat format = InfoTextFormat.PLAIN;
        int formatStart = InfoTextFormat.findStart(part);
        if (formatStart >= 0) {
            format = InfoTextFormat.read(part.substring(formatStart + 1));
            if (format.isBroken()) {
                return brokenPiece(mistakes, format.getMistake());
            }
            part = part.substring(0, formatStart)
                .trim();
        }
        InfoTextFormat shownAs = format;
        InfoTag tag = InfoTags.find(part);
        if (tag != null) {
            return (out, tick, markMistakes) -> appendValue(out, shownAs.apply(tag.getValue(tick)));
        }
        InfoTextExpression expression = InfoTextExpression.read(part);
        if (expression.isBroken()) {
            return brokenPiece(mistakes, expression.getMistake());
        }
        return (out, tick, markMistakes) -> appendValue(out, shownAs.apply(expression.evaluate(tick)));
    }

    private static void appendValue(StringBuilder out, String text) {
        out.append(text != null ? text : BROKEN);
    }

    /**
     * The line as it is drawn right now, or null while an if leaves it empty. Marking makes the {?} of mistakes red.
     */
    String getText(boolean markMistakes) {
        int tick = InfoTags.getTick();
        StringBuilder out = new StringBuilder();
        appendAll(pieces, out, tick, markMistakes);
        String text = out.toString();
        return hasIf && EnumChatFormatting.getTextWithoutFormattingCodes(text)
            .isEmpty() ? null : text;
    }

    List<InfoTextMistake> getMistakes() {
        return mistakes;
    }

    private static void appendAll(List<Piece> pieces, StringBuilder out, int tick, boolean markMistakes) {
        for (Piece piece : pieces) {
            piece.appendTo(out, tick, markMistakes);
        }
    }

    private interface Piece {

        void appendTo(StringBuilder out, int tick, boolean markMistakes);
    }

    /** An {if} block with its {else_if} and {else} parts. Shows the first part whose check is true. */
    private static final class IfPiece implements Piece {

        private final List<InfoTextExpression> checks = new ArrayList<>();
        private final List<List<Piece>> branches = new ArrayList<>();
        private List<Piece> otherwise;
        private List<Piece> current;
        private boolean broken;

        private void addBranch(String check, List<InfoTextMistake> mistakes) {
            InfoTextExpression expression = InfoTextExpression.read(check);
            if (expression.isBroken()) {
                mistakes.add(expression.getMistake());
                broken = true;
            } else if (!expression.canBeCheck()) {
                mistakes.add(new InfoTextMistake("not_a_check", check.trim()));
                broken = true;
            }
            checks.add(expression);
            current = new ArrayList<>();
            branches.add(current);
        }

        private void startOtherwise() {
            otherwise = new ArrayList<>();
            current = otherwise;
        }

        @Override
        public void appendTo(StringBuilder out, int tick, boolean markMistakes) {
            if (broken) {
                out.append(getBroken(markMistakes));
                return;
            }
            for (int i = 0; i < checks.size(); i++) {
                Object result = checks.get(i)
                    .evaluate(tick);
                if (!(result instanceof Boolean)) {
                    out.append(result == null ? BROKEN : getBroken(markMistakes));
                    return;
                }
                if ((Boolean) result) {
                    appendAll(branches.get(i), out, tick, markMistakes);
                    return;
                }
            }
            if (otherwise != null) {
                appendAll(otherwise, out, tick, markMistakes);
            }
        }
    }
}
