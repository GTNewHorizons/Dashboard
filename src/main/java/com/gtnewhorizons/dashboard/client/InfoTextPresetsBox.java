package com.gtnewhorizons.dashboard.client;

import java.util.function.Consumer;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The Info Text editor's ready-made lines, in groups, one per row, to click into the block. */
@SideOnly(Side.CLIENT)
final class InfoTextPresetsBox extends InfoTextListBox<InfoTextPresetsBox.Preset> {

    private static final int TEXT_PADDING = 3;

    // TODO: Placeholder lines until real presets. A group's heading, then its lines
    private static final Preset[] PRESETS = { Preset.heading("position"),
        new Preset("position", "X: {x}  Y: {y}  Z: {z}"), new Preset("chunk", "Chunk: {chunk}"),
        Preset.heading("world"), new Preset("biome", "Biome: {biome}"),
        new Preset("dimension", "Dimension: {dimension}"), Preset.heading("time"),
        new Preset("day_time", "Day {day}, {time}"), Preset.heading("player"), new Preset("fps", "FPS: {fps}"),
        new Preset("player", "Player: {username}") };

    /** onPick gets the clicked line. */
    InfoTextPresetsBox(FontRenderer font, Consumer<String> onPick) {
        super(font, onPick);
    }

    @Override
    void buildRows() {}

    @Override
    int getRowCount() {
        return PRESETS.length;
    }

    @Override
    void drawRow(int row, int rowY, Preset hovered) {
        Preset preset = PRESETS[row];
        if (preset.isHeading()) {
            drawHeading(translate("group." + preset.name), rowY);
            return;
        }
        int left = bounds.x + PADDING;
        Gui.drawRect(left, rowY, getRowsRight(), rowY + ROW_HEIGHT - 1, ColorUtils.sectionHeader.getColor());
        font.drawStringWithShadow(
            GuiHelpers.fitToWidth(font, preset.line, getRowsRight() - left - TEXT_PADDING * 2),
            left + TEXT_PADDING,
            rowY + 2,
            (preset == hovered ? ColorUtils.buttonTextHovered : ColorUtils.buttonText).getColor());
    }

    @Override
    Preset getItemAt(int row, int mouseX) {
        Preset preset = PRESETS[row];
        return !preset.isHeading() && mouseX >= bounds.x + PADDING && mouseX < getRowsRight() ? preset : null;
    }

    @Override
    String getText(Preset preset) {
        return preset.line;
    }

    @Override
    String getTooltipKey(Preset preset) {
        return "dashboard.info_text.preset." + preset.name;
    }

    static final class Preset {

        private final String name;
        private final String line;

        private Preset(String name, String line) {
            this.name = name;
            this.line = line;
        }

        private static Preset heading(String group) {
            return new Preset(group, null);
        }

        private boolean isHeading() {
            return line == null;
        }
    }
}
