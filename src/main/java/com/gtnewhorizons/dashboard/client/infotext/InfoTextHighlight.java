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
        COLOR,
        MISTAKE
    }

    /** Colors darker than this are lightened. */
    private static final int MIN_BRIGHTNESS = 64;
    /** How far a dark color is moved towards white, from 0 to 1. */
    private static final float LIGHTEN = 0.4F;

    private InfoTextHighlight() {}

    /** One kind per character of the text. Works on a whole line or one row of the Expanded view. */
    public static Result read(String text) {
        Kind[] kinds = new Kind[text.length()];
        int[] colors = new int[text.length()];
        Arrays.fill(kinds, Kind.TEXT);
        int index = 0;
        while (index < text.length()) {
            char current = text.charAt(index);
            if (current == '\\' && index + 1 < text.length() && InfoTextLine.isBrace(text.charAt(index + 1))) {
                index += 2;
            } else if (current == '{') {
                int end = InfoTextLine.findPartEnd(text, index);
                if (end < 0) {
                    Arrays.fill(kinds, index, text.length(), Kind.MISTAKE);
                    break;
                }
                markPart(kinds, colors, text, index, end);
                index = end + 1;
            } else {
                index++;
            }
        }
        return new Result(kinds, colors);
    }

    /** The part from its { at open to its } at close. */
    private static void markPart(Kind[] kinds, int[] colors, String text, int open, int close) {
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
        } else if (InfoTextColors.read(part) != null) {
            markColor(kinds, colors, part, partStart);
        } else {
            int formatStart = InfoTextFormat.findStart(part);
            String value = formatStart < 0 ? part : part.substring(0, formatStart);
            if (part.startsWith("icon:")) {
                Arrays.fill(kinds, partStart, partStart + value.length(), Kind.ICON);
            } else {
                markExpression(kinds, value, partStart);
            }
            if (formatStart >= 0) {
                markFormats(kinds, part, partStart, formatStart);
            }
        }
    }

    /** The formats after the first |, with each | between them as a symbol. */
    private static void markFormats(Kind[] kinds, String part, int start, int formatStart) {
        for (int i = formatStart; i < part.length(); i++) {
            kinds[start + i] = part.charAt(i) == '|' ? Kind.SYMBOL : Kind.FORMAT;
        }
    }

    /**
     * Each color word in its own color, like red or both colors of a gradient. Other words, like gradient or bold, as
     * tags.
     */
    private static void markColor(Kind[] kinds, int[] colors, String part, int start) {
        int wordStart = 0;
        while (wordStart < part.length()) {
            int wordEnd = part.indexOf(' ', wordStart);
            if (wordEnd < 0) {
                wordEnd = part.length();
            }
            Integer rgb = InfoTextColors.getRgb(part.substring(wordStart, wordEnd));
            Arrays.fill(kinds, start + wordStart, start + wordEnd, rgb != null ? Kind.COLOR : Kind.TAG);
            if (rgb != null) {
                Arrays.fill(colors, start + wordStart, start + wordEnd, getReadable(rgb));
            }
            wordStart = wordEnd + 1;
        }
    }

    /** As solid ARGB, lightened when too dark to read. */
    private static int getReadable(int rgb) {
        int red = rgb >> 16 & 0xFF;
        int green = rgb >> 8 & 0xFF;
        int blue = rgb & 0xFF;
        if ((red * 299 + green * 587 + blue * 114) / 1000 < MIN_BRIGHTNESS) {
            red += (int) ((255 - red) * LIGHTEN);
            green += (int) ((255 - green) * LIGHTEN);
            blue += (int) ((255 - blue) * LIGHTEN);
        }
        return 0xFF000000 | red << 16 | green << 8 | blue;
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
                default -> InfoTextExpression.isFunction(token) ? Kind.KEYWORD : Kind.TAG;
            };
        }
        return Kind.SYMBOL;
    }

    /** Per character of the text. */
    public static final class Result {

        public final Kind[] kinds;
        public final int[] colors;

        private Result(Kind[] kinds, int[] colors) {
            this.kinds = kinds;
            this.colors = colors;
        }
    }
}
