package com.gtnewhorizons.dashboard.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

import com.gtnewhorizons.dashboard.client.infotext.InfoTag;
import com.gtnewhorizons.dashboard.client.infotext.InfoTags;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The Info Text editor's list of tags, in groups, as entries to click into a line. */
@SideOnly(Side.CLIENT)
final class InfoTextTagsBox extends InfoTextListBox<InfoTextTagsBox.TagEntry> {

    private static final int ENTRY_PADDING = 3;
    private static final int ENTRY_GAP = 3;

    // TODO: Searchbox

    private final List<Row> rows = new ArrayList<>();

    /** onPick gets the clicked tag, like "{x}". */
    InfoTextTagsBox(FontRenderer font, Consumer<String> onPick) {
        super(font, onPick);
    }

    /** Each group under its heading, its entries filling each row and wrapping to the next one when out of room. */
    @Override
    void buildRows() {
        rows.clear();
        Map<String, List<InfoTag>> groups = new LinkedHashMap<>();
        for (InfoTag tag : InfoTags.getAll()) {
            groups.computeIfAbsent(tag.getGroup(), group -> new ArrayList<>())
                .add(tag);
        }
        int left = bounds.x + PADDING;
        for (Map.Entry<String, List<InfoTag>> group : groups.entrySet()) {
            rows.add(new Row(translate("group." + group.getKey())));
            Row row = new Row(null);
            int entryX = left;
            for (InfoTag tag : group.getValue()) {
                String text = InfoTags.getShortestTag(tag);
                int entryWidth = font.getStringWidth(text) + ENTRY_PADDING * 2;
                if (entryX + entryWidth > getRowsRight() && !row.entries.isEmpty()) {
                    rows.add(row);
                    row = new Row(null);
                    entryX = left;
                }
                row.entries.add(new TagEntry(tag, text, entryX, entryWidth));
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
                entry.text,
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
        return entry.text;
    }

    @Override
    String getTooltipKey(TagEntry entry) {
        return entry.tag.getTooltipKey();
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

        private final InfoTag tag;
        private final String text;
        private final int x;
        private final int width;

        private TagEntry(InfoTag tag, String text, int x, int width) {
            this.tag = tag;
            this.text = text;
            this.x = x;
            this.width = width;
        }
    }
}
