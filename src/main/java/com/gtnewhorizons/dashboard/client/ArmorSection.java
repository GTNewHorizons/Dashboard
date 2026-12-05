package com.gtnewhorizons.dashboard.client;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.StatCollector;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.gtnewhorizons.dashboard.DashboardConfig;
import com.gtnewhorizons.dashboard.api.HudElement;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The armor slot settings in the Customize screen. */
@SideOnly(Side.CLIENT)
final class ArmorSection extends CustomizeSection {

    private static final int BUTTON_RESET = 601;
    private static final int BUTTON_EMPTY_ICON = 602;
    private static final int BUTTON_BACKGROUND = 603;
    private static final int BUTTON_DAMAGE_BAR = 604;
    private static final int BUTTON_DURABILITY_STYLE = 605;
    private static final int BUTTON_DURABILITY = 610;
    private static final String[] PIECE_NAMES = { "helmet", "chestplate", "leggings", "boots" };

    private final GuiButton[][] settingRows;
    private final GuiButton[][] durabilityRows;
    private final HudElement[] durabilityElements = ArmorHud.getDurabilityElements();

    ArmorSection(int leftX, int rightX, int buttonWidth, int resetWidth) {
        super(BUTTON_RESET, resetWidth);
        settingRows = new GuiButton[][] {
            { GuiHelpers.button(BUTTON_BACKGROUND, leftX, buttonWidth),
                GuiHelpers.button(BUTTON_EMPTY_ICON, rightX, buttonWidth) },
            { GuiHelpers.button(BUTTON_DAMAGE_BAR, leftX, buttonWidth),
                GuiHelpers.button(BUTTON_DURABILITY_STYLE, rightX, buttonWidth) } };
        durabilityRows = new GuiButton[][] {
            { GuiHelpers.button(BUTTON_DURABILITY, leftX, buttonWidth),
                GuiHelpers.button(BUTTON_DURABILITY + 1, rightX, buttonWidth) },
            { GuiHelpers.button(BUTTON_DURABILITY + 2, leftX, buttonWidth),
                GuiHelpers.button(BUTTON_DURABILITY + 3, rightX, buttonWidth) } };
        updateButtons();
    }

    GuiButton[][] getSettingRows() {
        return settingRows;
    }

    GuiButton[][] getDurabilityRows() {
        return durabilityRows;
    }

    private void updateButtons() {
        for (GuiButton[][] rows : new GuiButton[][][] { settingRows, durabilityRows }) {
            for (GuiButton[] row : rows) {
                for (GuiButton button : row) {
                    ButtonFit.setLabel(button, getName(button.id) + ": " + getValue(button.id), false);
                }
            }
        }
        resetButton.enabled = !isDefault();
    }

    private boolean isDefault() {
        for (HudElement element : durabilityElements) {
            if (HudLayout.isVisible(element)) {
                return false;
            }
        }
        return DashboardConfig.armorSlotBackground && DashboardConfig.armorEmptyIcon
            && DashboardConfig.armorDamageBar
            && DashboardConfig.armorDurabilityStyle == NumberStyle.PERCENT;
    }

    private String getValue(int buttonId) {
        return switch (buttonId) {
            case BUTTON_BACKGROUND -> GuiHelpers.getOnOff(DashboardConfig.armorSlotBackground);
            case BUTTON_EMPTY_ICON -> GuiHelpers.getOnOff(DashboardConfig.armorEmptyIcon);
            case BUTTON_DAMAGE_BAR -> GuiHelpers.getOnOff(DashboardConfig.armorDamageBar);
            case BUTTON_DURABILITY_STYLE -> ArmorHud.getSampleDurability();
            default -> GuiHelpers.getOnOff(HudLayout.isVisible(durabilityElements[buttonId - BUTTON_DURABILITY]));
        };
    }

    private static String getName(int buttonId) {
        return StatCollector.translateToLocal("dashboard.armor." + getKey(buttonId));
    }

    private static String getKey(int buttonId) {
        return switch (buttonId) {
            case BUTTON_BACKGROUND -> "background";
            case BUTTON_EMPTY_ICON -> "empty_icon";
            case BUTTON_DAMAGE_BAR -> "damage_bar";
            case BUTTON_DURABILITY_STYLE -> "durability_style";
            default -> PIECE_NAMES[buttonId - BUTTON_DURABILITY] + "_durability";
        };
    }

    @Override
    List<String> getTooltip(GuiButton button) {
        if (button.id < BUTTON_EMPTY_ICON || button.id >= BUTTON_DURABILITY + PIECE_NAMES.length) {
            return null;
        }
        if (button.id == BUTTON_DURABILITY_STYLE) {
            return GuiBarCustomize.getValueTooltip(
                "dashboard.armor.durability_style.tooltip",
                DashboardConfig.armorDurabilityStyle.getDisplayName());
        }
        String key = button.id >= BUTTON_DURABILITY ? "durability" : getKey(button.id);
        return GuiHelpers.getTooltip("dashboard.armor." + key + ".tooltip");
    }

    @Override
    boolean actionPerformed(GuiButton button) {
        if (button.id >= BUTTON_DURABILITY && button.id < BUTTON_DURABILITY + PIECE_NAMES.length) {
            HudElement element = durabilityElements[button.id - BUTTON_DURABILITY];
            HudLayout.setVisible(element, !HudLayout.isVisible(element));
            updateButtons();
            return true;
        }
        switch (button.id) {
            case BUTTON_BACKGROUND -> DashboardConfig.armorSlotBackground = !DashboardConfig.armorSlotBackground;
            case BUTTON_EMPTY_ICON -> DashboardConfig.armorEmptyIcon = !DashboardConfig.armorEmptyIcon;
            case BUTTON_DAMAGE_BAR -> DashboardConfig.armorDamageBar = !DashboardConfig.armorDamageBar;
            case BUTTON_DURABILITY_STYLE -> {
                NumberStyle[] styles = NumberStyle.values();
                DashboardConfig.armorDurabilityStyle = styles[GuiHelpers
                    .wrap(DashboardConfig.armorDurabilityStyle.ordinal() + GuiHelpers.getClickStep(), styles.length)];
            }
            case BUTTON_RESET -> {
                DashboardConfig.armorSlotBackground = true;
                DashboardConfig.armorEmptyIcon = true;
                DashboardConfig.armorDamageBar = true;
                DashboardConfig.armorDurabilityStyle = NumberStyle.PERCENT;
                for (HudElement element : durabilityElements) {
                    HudLayout.setVisible(element, false);
                }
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
