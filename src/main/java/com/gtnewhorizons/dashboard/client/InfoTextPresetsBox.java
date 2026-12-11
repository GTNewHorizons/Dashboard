package com.gtnewhorizons.dashboard.client;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The Info Text editor's ready-made lines, in groups, one per row, to click into the block. */
@SideOnly(Side.CLIENT)
final class InfoTextPresetsBox extends InfoTextListBox<InfoTextPresetsBox.Preset> {

    private static final int TEXT_PADDING = 3;

    // A group's heading, then its lines
    // TODO: Searchbox
    private static final Preset[] PRESETS = {
        // spotless:off
        Preset.heading("position"),
            Preset.line("X: {x}  Y: {y}  Z: {z}"),
            Preset.line("Chunk: {chunk_x}, {chunk_z}"),
            Preset.line("Facing: {facing}"),
            Preset.line("Speed: {speed|decimals=1} blocks/s"),
        Preset.heading("world"),
            Preset.line("Biome: {biome}"),
            Preset.line("Dimension: {dimension}"),
            Preset.line("Light: {light}{if light < 8} (mobs can spawn at night){end_if}"),
            Preset.line("Sky light: {sky_light}"),
            Preset.line("Weather: {weather}"),
            Preset.line("Moon: {moon_name}"),
            Preset.line("Temperature: {temperature}"),
        Preset.heading("time"),
            Preset.line("Day {day}, {time_24}"),
            Preset.line("Year {year}, day {day % 365 + 1}"),
            Preset.line("Time: {time_12}"),
            Preset.line("Clock: {real_time}"),
        Preset.heading("player"),
            Preset.line("Health: {health|round} / {max_health|round}"),
            Preset.line("Food: {food}  Saturation: {saturation|decimals=1}"),
            Preset.line("Armor: {armor}"),
            Preset.line("Level {xp_level} ({xp_total} XP)"),
            Preset.line("FPS: {fps}"),
            Preset.line("Player: {username}"),
        Preset.heading("held"),
            Preset.line("Holding: {held_name}"),
            Preset.line("Durability: {held_durability} / {held_max_durability}"),
            Preset.line("Durability: {held_durability / held_max_durability|percent|round}"),
        Preset.heading("server"),
            Preset.line("Ping: {ping} ms"),
            Preset.line("Players: {players}"),
            Preset.line("View distance: {view_distance} chunks") };
        // spotless:on

    private final String[] shownTexts = new String[PRESETS.length];

    /** onPick gets the clicked line. */
    InfoTextPresetsBox(FontRenderer font, Consumer<String> onPick) {
        super(font, onPick);
    }

    @Override
    void buildRows() {
        int lineWidth = getRowsRight() - bounds.x - PADDING - TEXT_PADDING * 2;
        for (int row = 0; row < PRESETS.length; row++) {
            Preset preset = PRESETS[row];
            shownTexts[row] = preset.isHeading() ? translate("group." + preset.group)
                : GuiHelpers.fitToWidth(font, preset.line, lineWidth);
        }
    }

    @Override
    int getRowCount() {
        return PRESETS.length;
    }

    @Override
    void drawRow(int row, int rowY, Preset hovered) {
        Preset preset = PRESETS[row];
        if (preset.isHeading()) {
            drawHeading(shownTexts[row], rowY);
            return;
        }
        int left = bounds.x + PADDING;
        Gui.drawRect(left, rowY, getRowsRight(), rowY + ROW_HEIGHT - 1, ColorUtils.sectionHeader.getColor());
        font.drawStringWithShadow(
            shownTexts[row],
            left + TEXT_PADDING,
            rowY + 2,
            (preset == hovered ? ColorUtils.buttonTextHovered : ColorUtils.buttonText).getColor());
    }

    @Override
    int getGapAbove(int row) {
        return PRESETS[row].isHeading() ? GROUP_GAP : 0;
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
    List<String> getTooltip(Preset preset) {
        int row = Arrays.asList(PRESETS)
            .indexOf(preset);
        return GuiHelpers.getCutTooltip(shownTexts[row], preset.line);
    }

    /** A group's heading, or a line to click. */
    static final class Preset {

        private final String group;
        private final String line;

        private Preset(String group, String line) {
            this.group = group;
            this.line = line;
        }

        private static Preset heading(String group) {
            return new Preset(group, null);
        }

        private static Preset line(String line) {
            return new Preset(null, line);
        }

        private boolean isHeading() {
            return line == null;
        }
    }
}
