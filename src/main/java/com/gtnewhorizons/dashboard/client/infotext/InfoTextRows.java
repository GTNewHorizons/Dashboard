package com.gtnewhorizons.dashboard.client.infotext;

import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * A line laid out like code for the editor's Expanded view: each {if}, {else_if}, {else} and {end_if} on its own row,
 * the parts inside them indented. The rows are cut straight from the line, so joining them gives it back exactly.
 */
@SideOnly(Side.CLIENT)
public final class InfoTextRows {

    private InfoTextRows() {}

    /** Always at least one row, so an empty line still has a text box. */
    public static List<Row> split(String line) {
        List<Row> rows = new ArrayList<>();
        int depth = 0;
        int rowStart = 0;
        int index = 0;
        while (index < line.length()) {
            char current = line.charAt(index);
            if (current == '\\' && index + 1 < line.length() && InfoTextLine.isBrace(line.charAt(index + 1))) {
                index += 2;
                continue;
            }
            int end = current == '{' ? InfoTextLine.findPartEnd(line, index) : -1;
            if (end < 0) {
                index++;
                continue;
            }
            String part = line.substring(index + 1, end)
                .trim();
            boolean opens = InfoTextLine.startsWithWord(part, "if");
            boolean continues = InfoTextLine.startsWithWord(part, "else_if") || "else".equals(part);
            boolean closes = "end_if".equals(part);
            if (opens || continues || closes) {
                addRow(rows, line.substring(rowStart, index), depth);
                if (continues || closes) {
                    depth = Math.max(0, depth - 1);
                }
                addRow(rows, line.substring(index, end + 1), depth);
                if (opens || continues) {
                    depth++;
                }
                rowStart = end + 1;
            }
            index = end + 1;
        }
        addRow(rows, line.substring(rowStart), depth);
        if (rows.isEmpty()) {
            rows.add(new Row("", 0));
        }
        return rows;
    }

    private static void addRow(List<Row> rows, String text, int depth) {
        if (!text.isEmpty()) {
            rows.add(new Row(text, depth));
        }
    }

    /** The rows back as the one line that is saved. */
    public static String join(List<String> texts) {
        return String.join("", texts);
    }

    /** One row's text, and how many ifs it sits inside. */
    public static final class Row {

        public final String text;
        public final int indent;

        private Row(String text, int indent) {
            this.text = text;
            this.indent = indent;
        }
    }
}
