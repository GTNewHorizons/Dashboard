package com.gtnewhorizons.dashboard.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.StatCollector;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.gtnewhorizons.dashboard.DashboardConfig;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The scoreboard settings in the Customize screen. */
@SideOnly(Side.CLIENT)
final class ScoreboardSection extends CustomizeSection {

    private static final int BUTTON_RESET = 501;
    private static final int BUTTON_NUMBERS = 502;

    private final GuiButton numbersButton;

    ScoreboardSection(int buttonWidth, int resetWidth) {
        super(BUTTON_RESET, resetWidth);
        numbersButton = GuiHelpers.button(BUTTON_NUMBERS, 0, buttonWidth);
        updateButtons();
    }

    GuiButton getNumbersButton() {
        return numbersButton;
    }

    private void updateButtons() {
        String numbers = DashboardConfig.scoreboardNumbers ? "shown" : "hidden";
        ButtonFit.setLabel(
            numbersButton,
            StatCollector.translateToLocal("dashboard.scoreboard.numbers") + ": "
                + StatCollector.translateToLocal("dashboard.customize." + numbers),
            false);
        resetButton.enabled = !DashboardConfig.scoreboardNumbers;
    }

    @Override
    List<String> getTooltip(GuiButton button) {
        if (button != numbersButton) {
            return null;
        }
        List<String> lines = new ArrayList<>();
        lines.add(StatCollector.translateToLocal("dashboard.scoreboard.numbers.title"));
        GuiHelpers.addGrayLines(lines, StatCollector.translateToLocal("dashboard.scoreboard.numbers.tooltip"));
        return lines;
    }

    @Override
    boolean actionPerformed(GuiButton button) {
        switch (button.id) {
            case BUTTON_NUMBERS -> DashboardConfig.scoreboardNumbers = !DashboardConfig.scoreboardNumbers;
            case BUTTON_RESET -> DashboardConfig.scoreboardNumbers = true;
            default -> {
                return false;
            }
        }
        ConfigurationManager.save(DashboardConfig.class);
        updateButtons();
        return true;
    }
}
