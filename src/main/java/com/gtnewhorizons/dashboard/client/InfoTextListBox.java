package com.gtnewhorizons.dashboard.client;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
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
    private static final int SEARCH_HEIGHT = 14;
    private static final int SEARCH_GAP = 3;
    private static final int MAX_SEARCH_LENGTH = 50;

    final FontRenderer font;
    HudBounds bounds = new HudBounds(0, 0, 0, 0);
    private final Consumer<String> onPick;
    private final Scrollbar scrollbar = new Scrollbar();
    private final GuiTextField search;
    private int[] keptRowTops;
    private int keptFirst = -1;

    /** onPick gets the clicked item's text. */
    InfoTextListBox(FontRenderer font, Consumer<String> onPick) {
        this.font = font;
        this.onPick = onPick;
        search = new GuiTextField(font, 0, 0, 0, SEARCH_HEIGHT);
        search.setMaxStringLength(MAX_SEARCH_LENGTH);
    }

    /** Called when placed or searched, since rows can depend on the width. Leaves out what does not match. */
    abstract void buildRows();

    /** The search in lower case, empty to show everything. */
    String getQuery() {
        return search.getText()
            .trim()
            .toLowerCase(Locale.ROOT);
    }

    /** Ignoring case. Query is from {@link #getQuery()}. */
    static boolean matches(String text, String query) {
        return text != null && text.toLowerCase(Locale.ROOT)
            .contains(query);
    }

    /** After the search box was clicked. Keys go to it then, not to the lines. */
    boolean isSearching() {
        return search.isFocused();
    }

    void stopSearching() {
        search.setFocused(false);
    }

    void keyTyped(char typedChar, int keyCode) {
        if (search.textboxKeyTyped(typedChar, keyCode)) {
            showSearch();
        }
    }

    /** Call every tick, so the typing cursor blinks. */
    void updateCursor() {
        search.updateCursorCounter();
    }

    /** From the top, where the first matches are. */
    private void showSearch() {
        scrollbar.scrollTo(0);
        place(bounds.x, bounds.y, bounds.width, bounds.height);
    }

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

    /** The search box across the top, the rows and their scrollbar below it. */
    void place(int x, int y, int width, int height) {
        bounds = new HudBounds(x, y, width, height);
        search.xPosition = x + PADDING;
        search.yPosition = y + PADDING;
        search.width = width - PADDING * 2;
        buildRows();
        keptFirst = -1;
        int scrollbarTop = getRowsTop() + PADDING;
        scrollbar.place(
            x + width - Scrollbar.WIDTH,
            scrollbarTop,
            bounds.getBottom() - scrollbarTop,
            getRowCount(),
            countLastRowsThatFit());
    }

    private int getRowsTop() {
        return bounds.y + PADDING + SEARCH_HEIGHT + SEARCH_GAP;
    }

    /** So scrolled to the bottom, the last row still fits whole. */
    private int countLastRowsThatFit() {
        int used = 0;
        int count = 0;
        for (int row = getRowCount() - 1; row >= 0; row--) {
            int needed = ROW_HEIGHT + (count > 0 ? getGapAbove(row + 1) : 0);
            if (used + needed > getRowsBottom() - getRowsTop()) {
                break;
            }
            used += needed;
            count++;
        }
        return Math.max(1, count);
    }

    /** The tops of the rows that fit, from the top shown row on. Kept until scrolled or placed again. */
    private int[] getShownRowTops() {
        int first = scrollbar.getFirst();
        if (first != keptFirst) {
            keptRowTops = findShownRowTops(first);
            keptFirst = first;
        }
        return keptRowTops;
    }

    private int[] findShownRowTops(int first) {
        int[] tops = new int[Math.max(0, getRowCount() - first)];
        int shown = 0;
        int y = getRowsTop();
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
        GuiHelpers.drawSearchBox(font, search);
        if (getRowCount() == 0) {
            font.drawStringWithShadow(
                StatCollector.translateToLocal("dashboard.search.none"),
                bounds.x + PADDING,
                getRowsTop() + 2,
                ColorUtils.textState.getColor());
            return;
        }
        GuiHelpers.startClip(bounds.x, bounds.y, bounds.width, bounds.height);
        try {
            T hovered = getHoveredItem(mouseX, mouseY);
            int[] tops = getShownRowTops();
            for (int i = 0; i < tops.length; i++) {
                drawRow(scrollbar.getFirst() + i, tops[i], hovered);
            }
        } finally {
            GuiHelpers.endClip();
        }
        scrollbar.draw(mouseX, mouseY);
    }

    /**
     * True if the click was inside the box. Clicking the search box starts typing, right-clicking it also empties it.
     * Clicking anywhere else stops typing.
     */
    boolean click(int mouseX, int mouseY, int mouseButton) {
        boolean overSearch = new HudBounds(search.xPosition, search.yPosition, search.width, search.height)
            .contains(mouseX, mouseY);
        if (mouseButton == 1 && overSearch
            && !search.getText()
                .isEmpty()) {
            search.setText("");
            showSearch();
        }
        search.mouseClicked(mouseX, mouseY, mouseButton);
        if (!contains(mouseX, mouseY)) {
            return false;
        }
        if (mouseButton != 0 || overSearch) {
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
