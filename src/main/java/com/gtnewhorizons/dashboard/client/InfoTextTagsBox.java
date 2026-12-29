package com.gtnewhorizons.dashboard.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.gtnewhorizons.dashboard.client.infotext.InfoTag;
import com.gtnewhorizons.dashboard.client.infotext.InfoTags;
import com.gtnewhorizons.dashboard.client.infotext.InfoTextColors;
import com.gtnewhorizons.dashboard.compat.AngelicaCompat;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The Info Text editor's list of tags, in groups, as entries to click into a line. */
@SideOnly(Side.CLIENT)
final class InfoTextTagsBox extends InfoTextListBox<InfoTextTagsBox.TagEntry> {

    private static final int ENTRY_PADDING = 3;
    private static final int ENTRY_GAP = 3;
    private static final String[] FORMATS = { "round", "floor", "decimals=1", "short", "separators", "percent", "time",
        "roman" };
    private static final String[] TEXT_FORMATS = { "lowercase", "uppercase", "capitalize" };
    private static final String[] ICONS = { "held", "look_block", "helmet", "chestplate", "leggings", "boots",
        "hotbar_1", "clock", "effects", "effect_1", "effect:speed", "ping", "texture:textures/items/apple.png" };
    private static final String[][] ANGELICA_COLORS = { { "#FF8800", "hex", "x", "angelica_color" },
        { "gradient #FF0000 #00FF00", "gradient", "g", "angelica_color" },
        { "rainbow", "rainbow", "q", "angelica_color" }, { "wave", "wave", "z", "angelica_style" },
        { "upside_down", "upside_down", "v", "angelica_style" },
        { "shadow #FF0000", "shadow_color", "u", "angelica_style" } };

    private final List<Row> rows = new ArrayList<>();

    /** onPick gets the clicked tag, like "{x}", or format, like "|round". */
    InfoTextTagsBox(FontRenderer font, Consumer<String> onPick) {
        super(font, onPick);
    }

    /**
     * Each group under its heading, its entries filling each row and wrapping to the next one when out of room.
     * Minecraft's tags come first, even when a mod registered its own before them, then the mods' tags, then the
     * colors, icons and formats.
     */
    @Override
    void buildRows() {
        rows.clear();
        Map<String, List<TagEntry>> groups = new LinkedHashMap<>();
        addTags(groups, true);
        addTags(groups, false);
        List<TagEntry> colors = new ArrayList<>();
        for (EnumChatFormatting formatting : EnumChatFormatting.values()) {
            colors.add(
                new TagEntry(
                    InfoTextColors.getTag(formatting),
                    InfoTextColors.getTooltipKey(formatting),
                    formatting.isColor() ? "minecraft_color" : "minecraft_style"));
        }
        for (String[] color : ANGELICA_COLORS) {
            if (AngelicaCompat.isSupported(color[2].charAt(0))) {
                colors.add(new TagEntry("{" + color[0] + "}", "dashboard.info_text.angelica." + color[1], color[3]));
            }
        }
        groups.put("colors", colors);
        List<TagEntry> icons = new ArrayList<>();
        for (String icon : ICONS) {
            String kind = icon.contains(":") ? icon.substring(0, icon.indexOf(':')) : icon;
            icons.add(new TagEntry("{icon:" + icon + "}", "dashboard.info_text.icon." + kind));
        }
        groups.put("icons", icons);
        List<TagEntry> formats = new ArrayList<>();
        for (String format : FORMATS) {
            formats.add(new TagEntry("|" + format, "dashboard.info_text.format." + format.split("=")[0], "number"));
        }
        for (String format : TEXT_FORMATS) {
            formats.add(new TagEntry("|" + format, "dashboard.info_text.format." + format, "text"));
        }
        formats.add(new TagEntry("|copy", "dashboard.info_text.format.copy", "click"));
        formats.add(new TagEntry("|run=/home", "dashboard.info_text.format.run", "click"));
        groups.put("formats", formats);
        String query = getQuery();
        int left = bounds.x + PADDING;
        for (Map.Entry<String, List<TagEntry>> group : groups.entrySet()) {
            String heading = translate("group." + group.getKey());
            List<TagEntry> shown = getMatches(group.getValue(), heading, query);
            if (shown.isEmpty()) {
                continue;
            }
            rows.add(new Row(heading));
            Row row = new Row(null);
            int entryX = left;
            TagEntry previous = null;
            for (TagEntry entry : shown) {
                boolean newKind = previous != null && !Objects.equals(entry.kind, previous.kind);
                previous = entry;
                entry.width = font.getStringWidth(entry.text) + ENTRY_PADDING * 2;
                if (newKind || entryX + entry.width > getRowsRight() && !row.entries.isEmpty()) {
                    rows.add(row);
                    row = new Row(null);
                    row.startsKind = newKind;
                    entryX = left;
                }
                entry.x = entryX;
                row.entries.add(entry);
                entryX += entry.width + ENTRY_GAP;
            }
            rows.add(row);
        }
    }

    private static void addTags(Map<String, List<TagEntry>> groups, boolean minecraft) {
        for (InfoTag tag : InfoTags.getAll()) {
            if (tag.getGroup() != null && tag.getId()
                .startsWith("minecraft:") == minecraft) {
                groups.computeIfAbsent(tag.getGroup(), group -> new ArrayList<>())
                    .add(new TagEntry(InfoTags.getShortestTag(tag), tag.getTooltipKey()));
            }
        }
    }

    /** The whole group when its heading matches, otherwise the entries whose text or tooltip does. */
    private static List<TagEntry> getMatches(List<TagEntry> entries, String heading, String query) {
        if (query.isEmpty() || matches(heading, query)) {
            return entries;
        }
        List<TagEntry> shown = new ArrayList<>();
        for (TagEntry entry : entries) {
            if (matches(entry.text, query) || matches(StatCollector.translateToLocal(entry.tooltipKey), query)) {
                shown.add(entry);
            }
        }
        return shown;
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
    boolean isHeading(int index) {
        return rows.get(index).heading != null;
    }

    @Override
    boolean startsKind(int index) {
        return rows.get(index).startsKind;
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
    List<String> getTooltip(TagEntry entry) {
        String[] parts = StatCollector.translateToLocal(entry.tooltipKey)
            .split("\\\\n", 2);
        List<String> lines = new ArrayList<>();
        lines.add(parts[0]);
        if (parts.length > 1) {
            GuiHelpers.addGrayLines(lines, parts[1]);
        }
        return lines;
    }

    /** A group's heading, or a row of its tags. */
    private static final class Row {

        private final String heading;
        private final List<TagEntry> entries = new ArrayList<>();
        private boolean startsKind;

        private Row(String heading) {
            this.heading = heading;
        }
    }

    static final class TagEntry {

        private final String text;
        private final String tooltipKey;
        private final String kind;
        private int x;
        private int width;

        private TagEntry(String text, String tooltipKey) {
            this(text, tooltipKey, null);
        }

        private TagEntry(String text, String tooltipKey, String kind) {
            this.text = text;
            this.tooltipKey = tooltipKey;
            this.kind = kind;
        }
    }
}
