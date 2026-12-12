package com.gtnewhorizons.dashboard.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.client.infotext.InfoTextColors;

import cpw.mods.fml.client.config.GuiUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Small squares for the 16 colors and a few styles, each adding its tag to the line, like a tag in the Tags box. */
@SideOnly(Side.CLIENT)
final class InfoTextColorGrid {

    private static final int CELL = 9;
    private static final int CELL_GAP = 2;
    private static final int COLOR_COLUMNS = 8;
    private static final float LETTER_SCALE = 0.75F;
    private static final int CAPITAL_HEIGHT = 7;
    private static final EnumChatFormatting[] STYLES = { EnumChatFormatting.BOLD, EnumChatFormatting.ITALIC,
        EnumChatFormatting.UNDERLINE, EnumChatFormatting.RESET };
    private static final String[] STYLE_LETTERS = { EnumChatFormatting.BOLD + "B", EnumChatFormatting.ITALIC + "I",
        EnumChatFormatting.UNDERLINE + "U", "R" };
    static final int WIDTH = (COLOR_COLUMNS + STYLES.length / 2) * (CELL + CELL_GAP) - CELL_GAP;

    private final Consumer<String> onPick;
    private final List<Cell> cells = new ArrayList<>();

    InfoTextColorGrid(Consumer<String> onPick) {
        this.onPick = onPick;
    }

    /** Two rows from the top left, the dark colors above the bright ones. */
    void place(int x, int y) {
        cells.clear();
        int index = 0;
        for (EnumChatFormatting formatting : EnumChatFormatting.values()) {
            if (formatting.isColor()) {
                cells.add(new Cell(formatting, null, x, y, index % COLOR_COLUMNS, index / COLOR_COLUMNS));
                index++;
            }
        }
        for (int i = 0; i < STYLES.length; i++) {
            cells.add(new Cell(STYLES[i], STYLE_LETTERS[i], x, y, COLOR_COLUMNS + i / 2, i % 2));
        }
    }

    void draw(FontRenderer font, int mouseX, int mouseY) {
        Cell hovered = getCellAt(mouseX, mouseY);
        for (Cell cell : cells) {
            HudBounds bounds = cell.bounds;
            if (cell.letter == null) {
                int color = GuiUtils.getColorCode(cell.formatting.getFormattingCode(), true);
                Gui.drawRect(bounds.x, bounds.y, bounds.getRight(), bounds.getBottom(), 0xFF000000 | color);
            } else {
                Gui.drawRect(
                    bounds.x,
                    bounds.y,
                    bounds.getRight(),
                    bounds.getBottom(),
                    ColorUtils.sectionHeader.getColor());
                PreviewDrawing.drawScaledString(
                    cell.letter,
                    bounds.x + (CELL - (font.getStringWidth(cell.letter) - 1) * LETTER_SCALE) / 2,
                    bounds.y + (CELL - CAPITAL_HEIGHT * LETTER_SCALE) / 2,
                    LETTER_SCALE,
                    (cell == hovered ? ColorUtils.buttonTextHovered : ColorUtils.buttonText).getColor());
            }
            if (cell == hovered) {
                GuiHudEditor.drawOutline(bounds, ColorUtils.buttonTextHovered.getColor());
            }
        }
    }

    /** True when the click hit a square. Shift+click copies the tag, like in the Tags box. */
    boolean click(int mouseX, int mouseY, int mouseButton) {
        Cell cell = getCellAt(mouseX, mouseY);
        if (cell == null || mouseButton != 0) {
            return false;
        }
        GuiHelpers.playClickSound();
        String tag = InfoTextColors.getTag(cell.formatting);
        if (GuiScreen.isShiftKeyDown()) {
            GuiScreen.setClipboardString(tag);
        } else {
            onPick.accept(tag);
        }
        return true;
    }

    /** The tag, then what it does. Null when the mouse is not on a square. */
    List<String> getTooltip(int mouseX, int mouseY) {
        Cell cell = getCellAt(mouseX, mouseY);
        if (cell == null) {
            return null;
        }
        List<String> lines = new ArrayList<>();
        lines.add(InfoTextColors.getTag(cell.formatting));
        GuiHelpers.addGrayLines(lines, StatCollector.translateToLocal(InfoTextColors.getTooltipKey(cell.formatting)));
        return lines;
    }

    private Cell getCellAt(int mouseX, int mouseY) {
        for (Cell cell : cells) {
            if (cell.bounds.contains(mouseX, mouseY)) {
                return cell;
            }
        }
        return null;
    }

    private static final class Cell {

        private final EnumChatFormatting formatting;
        /** Null for a color, drawn as a plain square. */
        private final String letter;
        private final HudBounds bounds;

        private Cell(EnumChatFormatting formatting, String letter, int x, int y, int column, int row) {
            this.formatting = formatting;
            this.letter = letter;
            bounds = new HudBounds(x + column * (CELL + CELL_GAP), y + row * (CELL + CELL_GAP), CELL, CELL);
        }
    }
}
