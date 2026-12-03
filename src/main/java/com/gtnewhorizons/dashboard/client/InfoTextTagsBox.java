package com.gtnewhorizons.dashboard.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;

import com.gtnewhorizons.dashboard.api.HudBounds;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The Info Text editor's list of tags, in groups, as entries to click into a line. */
@SideOnly(Side.CLIENT)
final class InfoTextTagsBox {

    private static final int PADDING = 4;
    private static final int ROW_HEIGHT = 12;
    private static final int ENTRY_PADDING = 3;
    private static final int ENTRY_GAP = 3;

    // TODO: Placeholder groups until the tag registry: the group's name, then its tags
    private static final String[][] GROUPS = { { "position", "x", "y", "z", "chunk" },
        { "world", "biome", "dimension" }, { "time", "day", "time" }, { "player", "fps", "username" } };

    private final FontRenderer font;
    private final Consumer<String> onPick;
    private final Scrollbar scrollbar = new Scrollbar();
    private final List<Row> rows = new ArrayList<>();
    private HudBounds bounds = new HudBounds(0, 0, 0, 0);
    private int visibleRows;

    /** onPick gets the clicked tag, like "{x}". */
    InfoTextTagsBox(FontRenderer font, Consumer<String> onPick) {
        this.font = font;
        this.onPick = onPick;
    }

    /** Entries fill each row and wrap to the next one when out of room. */
    void place(int x, int y, int width, int height) {
        bounds = new HudBounds(x, y, width, height);
        rows.clear();
        int rowsRight = x + width - PADDING - Scrollbar.WIDTH;
        for (String[] group : GROUPS) {
            rows.add(new Row(translate("group." + group[0])));
            Row row = new Row(null);
            int entryX = x + PADDING;
            for (String name : Arrays.copyOfRange(group, 1, group.length)) {
                int entryWidth = font.getStringWidth("{" + name + "}") + ENTRY_PADDING * 2;
                if (entryX + entryWidth > rowsRight && !row.entries.isEmpty()) {
                    rows.add(row);
                    row = new Row(null);
                    entryX = x + PADDING;
                }
                row.entries.add(new TagEntry(name, entryX, entryWidth));
                entryX += entryWidth + ENTRY_GAP;
            }
            rows.add(row);
        }
        visibleRows = Math.max(1, (height - PADDING * 2) / ROW_HEIGHT);
        scrollbar.place(x + width - Scrollbar.WIDTH, y, height, rows.size(), visibleRows);
    }

    boolean contains(int mouseX, int mouseY) {
        return bounds.contains(mouseX, mouseY);
    }

    void draw(int mouseX, int mouseY) {
        scrollbar.updateDrag(mouseY);
        GuiHelpers.startClip(bounds.x, bounds.y, bounds.width, bounds.height);
        TagEntry hovered = getEntryAt(mouseX, mouseY);
        int first = scrollbar.getFirst();
        for (int index = first; index < Math.min(rows.size(), first + visibleRows); index++) {
            Row row = rows.get(index);
            int rowY = getRowY(index);
            if (row.heading != null) {
                font.drawString(row.heading, bounds.x + PADDING, rowY + 2, ColorUtils.textState.getColor());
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
        GuiHelpers.endClip();
        scrollbar.draw(mouseX, mouseY);
    }

    /** True if the click was inside the box. Shift+click copies the tag instead of adding it. */
    boolean click(int mouseX, int mouseY, int mouseButton) {
        if (!contains(mouseX, mouseY)) {
            return false;
        }
        if (mouseButton != 0) {
            return true;
        }
        if (scrollbar.contains(mouseX, mouseY)) {
            scrollbar.grab(mouseX, mouseY);
            return true;
        }
        TagEntry entry = getEntryAt(mouseX, mouseY);
        if (entry != null) {
            GuiHelpers.playClickSound();
            if (GuiScreen.isShiftKeyDown()) {
                GuiScreen.setClipboardString(entry.getTag());
            } else {
                onPick.accept(entry.getTag());
            }
        }
        return true;
    }

    void scroll(int steps) {
        scrollbar.scroll(steps);
    }

    /** Null when the mouse is not on a tag. */
    List<String> getTooltip(int mouseX, int mouseY) {
        TagEntry entry = getEntryAt(mouseX, mouseY);
        return entry != null ? GuiHelpers.getTooltip("dashboard.info_text.tag." + entry.name) : null;
    }

    private TagEntry getEntryAt(int mouseX, int mouseY) {
        if (!contains(mouseX, mouseY) || scrollbar.contains(mouseX, mouseY)) {
            return null;
        }
        int offset = mouseY - bounds.y - PADDING;
        int index = scrollbar.getFirst() + offset / ROW_HEIGHT;
        if (offset < 0 || index >= rows.size() || index >= scrollbar.getFirst() + visibleRows) {
            return null;
        }
        if (mouseY >= getRowY(index) + ROW_HEIGHT - 1) {
            return null;
        }
        for (TagEntry entry : rows.get(index).entries) {
            if (mouseX >= entry.x && mouseX < entry.x + entry.width) {
                return entry;
            }
        }
        return null;
    }

    private int getRowY(int index) {
        return bounds.y + PADDING + (index - scrollbar.getFirst()) * ROW_HEIGHT;
    }

    private static String translate(String key) {
        return StatCollector.translateToLocal("dashboard.info_text." + key);
    }

    /** A group's heading, or a row of its tags. */
    private static final class Row {

        private final String heading;
        private final List<TagEntry> entries = new ArrayList<>();

        private Row(String heading) {
            this.heading = heading;
        }
    }

    private static final class TagEntry {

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
