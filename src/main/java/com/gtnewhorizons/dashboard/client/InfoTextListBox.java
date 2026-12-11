package com.gtnewhorizons.dashboard.client;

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

    final FontRenderer font;
    HudBounds bounds = new HudBounds(0, 0, 0, 0);
    private final Consumer<String> onPick;
    private final Scrollbar scrollbar = new Scrollbar();
    private int visibleRows;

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

    String getTooltipKey(T item) {
        return null;
    }

    void place(int x, int y, int width, int height) {
        bounds = new HudBounds(x, y, width, height);
        buildRows();
        visibleRows = Math.max(1, (height - PADDING * 2) / ROW_HEIGHT);
        scrollbar.place(x + width - Scrollbar.WIDTH, y, height, getRowCount(), visibleRows);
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
        int first = scrollbar.getFirst();
        for (int row = first; row < Math.min(getRowCount(), first + visibleRows); row++) {
            drawRow(row, getRowY(row), hovered);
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
        String key = item != null ? getTooltipKey(item) : null;
        return key != null ? GuiHelpers.getTooltip(key) : null;
    }

    /** Leaves out the scrollbar and the 1 pixel gap under each row. */
    private T getHoveredItem(int mouseX, int mouseY) {
        if (!contains(mouseX, mouseY) || scrollbar.contains(mouseX, mouseY)) {
            return null;
        }
        int offset = mouseY - bounds.y - PADDING;
        int row = scrollbar.getFirst() + offset / ROW_HEIGHT;
        if (offset < 0 || row >= getRowCount()
            || row >= scrollbar.getFirst() + visibleRows
            || mouseY >= getRowY(row) + ROW_HEIGHT - 1) {
            return null;
        }
        return getItemAt(row, mouseX);
    }

    private int getRowY(int row) {
        return bounds.y + PADDING + (row - scrollbar.getFirst()) * ROW_HEIGHT;
    }

    static String translate(String key) {
        return StatCollector.translateToLocal("dashboard.info_text." + key);
    }
}
