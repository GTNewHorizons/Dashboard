package com.gtnewhorizons.dashboard.client.infotext;

import java.util.ArrayList;
import java.util.List;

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

    private InfoTextLine(List<Piece> pieces) {
        this.pieces = pieces;
    }

    static InfoTextLine read(String line) {
        List<Piece> pieces = new ArrayList<>();
        StringBuilder text = new StringBuilder();
        int index = 0;
        while (index < line.length()) {
            char current = line.charAt(index);
            if (current == '\\' && index + 1 < line.length() && isBrace(line.charAt(index + 1))) {
                text.append(line.charAt(index + 1));
                index += 2;
            } else if (current == '{') {
                addText(pieces, text);
                int end = line.indexOf('}', index + 1);
                pieces.add(readPart(end < 0 ? null : line.substring(index + 1, end)));
                index = end < 0 ? line.length() : end + 1;
            } else {
                text.append(current);
                index++;
            }
        }
        addText(pieces, text);
        return new InfoTextLine(pieces);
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

    /** Null when the part was never closed. A tag, or broken when there is no such tag. */
    private static Piece readPart(String part) {
        InfoTag tag = part != null ? InfoTags.find(part.trim()) : null;
        if (tag == null) {
            return (out, tick) -> out.append(BROKEN);
        }
        return (out, tick) -> {
            Object value = tag.getValue(tick);
            out.append(value != null ? value : BROKEN);
        };
    }

    /** The line as it is drawn right now. */
    String getText() {
        int tick = InfoTags.getTick();
        StringBuilder out = new StringBuilder();
        for (Piece piece : pieces) {
            piece.appendTo(out, tick);
        }
        return out.toString();
    }

    private interface Piece {

        void appendTo(StringBuilder out, int tick);
    }
}
