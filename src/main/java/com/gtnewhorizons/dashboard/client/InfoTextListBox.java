package com.gtnewhorizons.dashboard.client;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;

import com.gtnewhorizons.dashboard.api.HudBounds;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * A scrolling box of rows in the Info Text editor, whose items are clicked into the lines. Shift+click copies an item
 * instead.
 *
 * @param <T> what can be clicked on a row
 */
@SideOnly(Side.CLIENT)
abstract class InfoTextListBox<T> {

    static final int PADDING = 4;
    static final int ROW_HEIGHT = 12;
    private static final int GROUP_GAP = 4;
    private static final int ITEM_ROW_GAP = 2;
    private static final int KIND_GAP = 5;

    final FontRenderer font;
    HudBounds bounds = new HudBounds(0, 0, 0, 0);
    private final Consumer<String> onPick;
    private final Scrollbar scrollbar = new Scrollbar();

    /** onPick gets the clicked item's text. */
    InfoTextListBox(FontRenderer font, Consumer<String> onPick) {
        this.font = font;
        this.onPick = onPick;
    }

    /** Called when placed, since rows can depend on the width. */
    abstract void buildRows();

    abstract int getRowCount();

    abstract void drawRow(int row, int rowY, T hovered);

    /** Null when nothing clickable is there. */
    abstract T getItemAt(int row, int mouseX);

    abstract String getText(T item);

    List<String> getTooltip(T item) {
        return null;
    }

    abstract boolean isHeading(int row);

    /** The first row of another kind of item in the same group, like Minecraft's styles after its colors. */
    boolean startsKind(int row) {
        return false;
    }

    /** Space between rows, on top of the 1 pixel under each row. Left out above the top shown row. */
    private int getGapAbove(int row) {
        if (isHeading(row)) {
            return GROUP_GAP;
        }
        if (row == 0 || isHeading(row - 1)) {
            return 0;
        }
        return startsKind(row) ? KIND_GAP : ITEM_ROW_GAP;
    }

    void place(int x, int y, int width, int height) {
        bounds = new HudBounds(x, y, width, height);
        buildRows();
        scrollbar.place(x + width - Scrollbar.WIDTH, y, height, getRowCount(), countLastRowsThatFit());
    }

    /** So scrolled to the bottom, the last row still fits whole. */
    private int countLastRowsThatFit() {
        int used = 0;
        int count = 0;
        for (int row = getRowCount() - 1; row >= 0; row--) {
            int needed = ROW_HEIGHT + (count > 0 ? getGapAbove(row + 1) : 0);
            if (used + needed > getRowsBottom() - bounds.y - PADDING) {
                break;
            }
            used += needed;
            count++;
        }
        return Math.max(1, count);
    }

    /** The tops of the rows that fit, from the top shown row on. */
    private int[] getShownRowTops() {
        int first = scrollbar.getFirst();
        int[] tops = new int[Math.max(0, getRowCount() - first)];
        int shown = 0;
        int y = bounds.y + PADDING;
        for (int row = first; row < getRowCount(); row++) {
            if (row > first) {
                y += getGapAbove(row);
            }
            if (y + ROW_HEIGHT > getRowsBottom()) {
                break;
            }
            tops[shown++] = y;
            y += ROW_HEIGHT;
        }
        return Arrays.copyOf(tops, shown);
    }

    private int getRowsBottom() {
        return bounds.getBottom() - PADDING;
    }

    void drawHeading(String heading, int rowY) {
        font.drawString(heading, bounds.x + PADDING, rowY + 2, ColorUtils.textState.getColor());
    }

    /** Rows stop here, left of the scrollbar. */
    int getRowsRight() {
        return bounds.getRight() - PADDING - Scrollbar.WIDTH;
    }

    boolean contains(int mouseX, int mouseY) {
        return bounds.contains(mouseX, mouseY);
    }

    void draw(int mouseX, int mouseY) {
        scrollbar.updateDrag(mouseY);
        GuiHelpers.startClip(bounds.x, bounds.y, bounds.width, bounds.height);
        T hovered = getHoveredItem(mouseX, mouseY);
        int[] tops = getShownRowTops();
        for (int i = 0; i < tops.length; i++) {
            drawRow(scrollbar.getFirst() + i, tops[i], hovered);
        }
        GuiHelpers.endClip();
        scrollbar.draw(mouseX, mouseY);
    }

    /** True if the click was inside the box. */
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
        T item = getHoveredItem(mouseX, mouseY);
        if (item != null) {
            GuiHelpers.playClickSound();
            if (GuiScreen.isShiftKeyDown()) {
                GuiScreen.setClipboardString(getText(item));
            } else {
                onPick.accept(getText(item));
            }
        }
        return true;
    }

    void scroll(int steps) {
        scrollbar.scroll(steps);
    }

    /** Null when the mouse is not on an item, or the item has no tooltip. */
    List<String> getTooltip(int mouseX, int mouseY) {
        T item = getHoveredItem(mouseX, mouseY);
        return item != null ? getTooltip(item) : null;
    }

    /** Leaves out the scrollbar, the gaps and the 1 pixel gap under each row. */
    private T getHoveredItem(int mouseX, int mouseY) {
        if (!contains(mouseX, mouseY) || scrollbar.contains(mouseX, mouseY)) {
            return null;
        }
        int[] tops = getShownRowTops();
        for (int i = 0; i < tops.length; i++) {
            if (mouseY >= tops[i] && mouseY < tops[i] + ROW_HEIGHT - 1) {
                return getItemAt(scrollbar.getFirst() + i, mouseX);
            }
        }
        return null;
    }

    static String translate(String key) {
        return StatCollector.translateToLocal("dashboard.info_text." + key);
    }
}
