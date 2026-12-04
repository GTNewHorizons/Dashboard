package com.gtnewhorizons.dashboard.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The Info Text editor's list of tags, in groups, as entries to click into a line. */
@SideOnly(Side.CLIENT)
final class InfoTextTagsBox extends InfoTextListBox<InfoTextTagsBox.TagEntry> {

    private static final int ENTRY_PADDING = 3;
    private static final int ENTRY_GAP = 3;

    // TODO: Placeholder groups until the tag registry: the group's name, then its tags
    // TODO: Searchbox
    private static final String[][] GROUPS = { { "position", "x", "y", "z", "chunk" },
        { "world", "biome", "dimension" }, { "time", "day", "time" }, { "player", "fps", "username" } };

    private final List<Row> rows = new ArrayList<>();

    /** onPick gets the clicked tag, like "{x}". */
    InfoTextTagsBox(FontRenderer font, Consumer<String> onPick) {
        super(font, onPick);
    }

    /** Entries fill each row and wrap to the next one when out of room. */
    @Override
    void buildRows() {
        rows.clear();
        int left = bounds.x + PADDING;
        for (String[] group : GROUPS) {
            rows.add(new Row(translate("group." + group[0])));
            Row row = new Row(null);
            int entryX = left;
            for (String name : Arrays.copyOfRange(group, 1, group.length)) {
                int entryWidth = font.getStringWidth("{" + name + "}") + ENTRY_PADDING * 2;
                if (entryX + entryWidth > getRowsRight() && !row.entries.isEmpty()) {
                    rows.add(row);
                    row = new Row(null);
                    entryX = left;
                }
                row.entries.add(new TagEntry(name, entryX, entryWidth));
                entryX += entryWidth + ENTRY_GAP;
            }
            rows.add(row);
        }
    }

    @Override
    int getRowCount() {
        return rows.size();
    }

    @Override
    void drawRow(int index, int rowY, TagEntry hovered) {
        Row row = rows.get(index);
        if (row.heading != null) {
            drawHeading(row.heading, rowY);
        }
        for (TagEntry entry : row.entries) {
            Gui.drawRect(
                entry.x,
                rowY,
                entry.x + entry.width,
                rowY + ROW_HEIGHT - 1,
                ColorUtils.sectionHeader.getColor());
            font.drawStringWithShadow(
                entry.getTag(),
                entry.x + ENTRY_PADDING,
                rowY + 2,
                (entry == hovered ? ColorUtils.buttonTextHovered : ColorUtils.buttonText).getColor());
        }
    }

    @Override
    TagEntry getItemAt(int index, int mouseX) {
        for (TagEntry entry : rows.get(index).entries) {
            if (mouseX >= entry.x && mouseX < entry.x + entry.width) {
                return entry;
            }
        }
        return null;
    }

    @Override
    String getText(TagEntry entry) {
        return entry.getTag();
    }

    @Override
    String getTooltipKey(TagEntry entry) {
        return "dashboard.info_text.tag." + entry.name;
    }

    /** A group's heading, or a row of its tags. */
    private static final class Row {

        private final String heading;
        private final List<TagEntry> entries = new ArrayList<>();

        private Row(String heading) {
            this.heading = heading;
        }
    }

    static final class TagEntry {

        private final String name;
        private final int x;
        private final int width;

        private TagEntry(String name, int x, int width) {
            this.name = name;
            this.x = x;
            this.width = width;
        }

        private String getTag() {
            return "{" + name + "}";
        }
    }
}
