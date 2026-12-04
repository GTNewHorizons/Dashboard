package com.gtnewhorizons.dashboard.client;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.StatCollector;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.gtnewhorizons.dashboard.DashboardConfig;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The armor slot settings in the Customize screen. */
@SideOnly(Side.CLIENT)
final class ArmorSection extends CustomizeSection {

    private static final int BUTTON_RESET = 601;
    private static final int BUTTON_EMPTY_ICON = 602;
    private static final int BUTTON_BACKGROUND = 603;
    private static final int BUTTON_DAMAGE_BAR = 604;

    private final GuiButton[][] rows;

    ArmorSection(int leftX, int rightX, int buttonWidth, int resetWidth) {
        super(BUTTON_RESET, resetWidth);
        rows = new GuiButton[][] {
            { GuiHelpers.button(BUTTON_BACKGROUND, leftX, buttonWidth),
                GuiHelpers.button(BUTTON_EMPTY_ICON, rightX, buttonWidth) },
            { GuiHelpers.button(BUTTON_DAMAGE_BAR, leftX, buttonWidth) } };
        updateButtons();
    }

    GuiButton[][] getRows() {
        return rows;
    }

    private void updateButtons() {
        for (GuiButton[] row : rows) {
            for (GuiButton button : row) {
                ButtonFit.setLabel(button, getName(button.id) + ": " + GuiHelpers.getOnOff(isOn(button.id)), false);
            }
        }
        resetButton.enabled = !DashboardConfig.armorSlotBackground || !DashboardConfig.armorEmptyIcon
            || !DashboardConfig.armorDamageBar;
    }

    private static boolean isOn(int buttonId) {
        return switch (buttonId) {
            case BUTTON_BACKGROUND -> DashboardConfig.armorSlotBackground;
            case BUTTON_EMPTY_ICON -> DashboardConfig.armorEmptyIcon;
            default -> DashboardConfig.armorDamageBar;
        };
    }

    private static String getName(int buttonId) {
        return StatCollector.translateToLocal("dashboard.armor." + getKey(buttonId));
    }

    private static String getKey(int buttonId) {
        return switch (buttonId) {
            case BUTTON_BACKGROUND -> "background";
            case BUTTON_EMPTY_ICON -> "empty_icon";
            default -> "damage_bar";
        };
    }

    @Override
    List<String> getTooltip(GuiButton button) {
        if (button.id < BUTTON_EMPTY_ICON || button.id > BUTTON_DAMAGE_BAR) {
            return null;
        }
        return GuiHelpers.getTooltip("dashboard.armor." + getKey(button.id) + ".tooltip");
    }

    @Override
    boolean actionPerformed(GuiButton button) {
        switch (button.id) {
            case BUTTON_BACKGROUND -> DashboardConfig.armorSlotBackground = !DashboardConfig.armorSlotBackground;
            case BUTTON_EMPTY_ICON -> DashboardConfig.armorEmptyIcon = !DashboardConfig.armorEmptyIcon;
            case BUTTON_DAMAGE_BAR -> DashboardConfig.armorDamageBar = !DashboardConfig.armorDamageBar;
            case BUTTON_RESET -> {
                DashboardConfig.armorSlotBackground = true;
                DashboardConfig.armorEmptyIcon = true;
                DashboardConfig.armorDamageBar = true;
            }
            default -> {
                return false;
            }
        }
        ConfigurationManager.save(DashboardConfig.class);
        updateButtons();
        return true;
    }
}
