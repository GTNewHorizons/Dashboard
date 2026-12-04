package com.gtnewhorizons.dashboard.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;

import com.gtnewhorizons.dashboard.api.HudBounds;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A list that opens under a button in the HUD editor, with a scrollbar when it is too long to fit. */
@SideOnly(Side.CLIENT)
abstract class ScrollingDropdown {

    static final int ROW_HEIGHT = Icons.SMALL_SIZE;
    static final int PADDING = 3;
    private static final int SCROLLBAR_GAP = 2;
    private static final int MAX_VISIBLE_ROWS = 12;

    final FontRenderer font;
    private final Scrollbar scrollbar = new Scrollbar();
    private boolean open;
    private int x;
    private int y;
    private int visibleRows;

    ScrollingDropdown(FontRenderer font) {
        this.font = font;
    }

    abstract int getRowCount();

    /** Without the scrollbar. */
    abstract int getRowsWidth();

    abstract void drawRow(int row, int rowX, int rowY, boolean hovered);

    abstract void clickRow(int row, int mouseButton);

    /** Rows that can not be hovered or clicked, like headings. */
    boolean isClickable(int row) {
        return true;
    }

    /** Called before the list opens, to fill it with what is there now. */
    void onOpen() {}

    /** Room above the rows for {@link #drawTop}, like a search box. */
    int getTopHeight() {
        return 0;
    }

    void drawTop(int topX, int topY) {}

    /** Every click inside the list, before the rows and scrollbar get it. */
    void clickTop(int mouseX, int mouseY, int mouseButton) {}

    boolean isOpen() {
        return open;
    }

    void toggle() {
        if (open) {
            close();
        } else {
            onOpen();
            open = true;
        }
    }

    void close() {
        open = false;
        scrollbar.release();
    }

    /** Under the button, or above it when there is no room below. Long lists scroll. */
    void placeAt(GuiButton button, int screenWidth, int screenHeight) {
        int rowsThatFit = Math.max(1, (screenHeight - PADDING * 2 - getTopHeight()) / ROW_HEIGHT);
        visibleRows = Math.min(getRowCount(), Math.min(rowsThatFit, MAX_VISIBLE_ROWS));
        int height = getHeight();
        x = HudLayout.clampToScreen(button.xPosition, getWidth(), screenWidth);
        int below = button.yPosition + button.height;
        y = below + height <= screenHeight ? below
            : HudLayout.clampToScreen(button.yPosition - height, height, screenHeight);
        scrollbar.place(x + getRowsWidth(), getRowsTop(), visibleRows * ROW_HEIGHT, getRowCount(), visibleRows);
    }

    boolean contains(int mouseX, int mouseY) {
        return open && new HudBounds(x, y, getWidth(), getHeight()).contains(mouseX, mouseY);
    }

    void draw(int mouseX, int mouseY) {
        Gui.drawRect(x, y, x + getWidth(), y + getHeight(), ColorUtils.menuBackground.getColor());
        drawTop(x + PADDING, y + PADDING);
        int hovered = getRowAt(mouseX, mouseY);
        int firstRow = scrollbar.getFirst();
        for (int row = firstRow; row < firstRow + visibleRows; row++) {
            int rowY = getRowsTop() + (row - firstRow) * ROW_HEIGHT;
            if (row == hovered) {
                Gui.drawRect(x, rowY, x + getRowsWidth(), rowY + ROW_HEIGHT, ColorUtils.sectionHeader.getColor());
            }
            drawRow(row, x + PADDING, rowY, row == hovered);
        }
        scrollbar.draw(mouseX, mouseY);
    }

    /** Call every frame while open, so a dragged handle follows the mouse until the button is let go. */
    void updateHandleDrag(int mouseY) {
        scrollbar.updateDrag(mouseY);
    }

    /**
     * True if the click was on the list. Clicking the scrollbar grabs its handle, or moves it to the click first.
     */
    boolean click(int mouseX, int mouseY, int mouseButton) {
        if (!contains(mouseX, mouseY)) {
            return false;
        }
        clickTop(mouseX, mouseY, mouseButton);
        if (scrollbar.isNeeded() && mouseX >= x + getRowsWidth()) {
            scrollbar.grab(mouseX, mouseY);
            return true;
        }
        int row = getRowAt(mouseX, mouseY);
        if (row >= 0) {
            clickRow(row, mouseButton);
        }
        return true;
    }

    void scrollToTop() {
        scrollbar.scrollToTop();
    }

    void scroll(int rows) {
        scrollbar.scroll(rows);
    }

    /** -1 between rows, like on the padding, on the scrollbar and on rows that can not be clicked. */
    int getRowAt(int mouseX, int mouseY) {
        if (!contains(mouseX, mouseY) || mouseX >= x + getRowsWidth()) {
            return -1;
        }
        int offset = mouseY - getRowsTop();
        int row = scrollbar.getFirst() + offset / ROW_HEIGHT;
        return offset >= 0 && row < scrollbar.getFirst() + visibleRows && isClickable(row) ? row : -1;
    }

    private int getRowsTop() {
        return y + PADDING + getTopHeight();
    }

    private int getHeight() {
        return PADDING * 2 + getTopHeight() + visibleRows * ROW_HEIGHT;
    }

    /** Only when the list does not fit, so short lists stay as narrow as before. */
    private int getWidth() {
        return getRowCount() > visibleRows ? getRowsWidth() + Scrollbar.WIDTH + SCROLLBAR_GAP : getRowsWidth();
    }
}
