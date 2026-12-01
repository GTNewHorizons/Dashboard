package com.gtnewhorizons.dashboard.client;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.StatCollector;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.gtnewhorizons.dashboard.DashboardConfig;

import cpw.mods.fml.client.config.GuiSlider;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The status effect settings in the Customize screen. */
@SideOnly(Side.CLIENT)
final class StatusEffectsSection extends CustomizeSection implements GuiSlider.ISlider {

    private static final int BUTTON_BACKGROUND = 101;
    private static final int BUTTON_ICON = 102;
    private static final int BUTTON_NAME = 103;
    private static final int BUTTON_TIME = 104;
    private static final int BUTTON_STACK = 105;
    private static final int BUTTON_RESET = 106;
    private static final int BUTTON_SPACING = 107;
    private static final int BUTTON_PULSE = 108;
    private static final int BUTTON_GROUP = 109;
    private static final int BUTTON_SORT = 110;
    private static final int BUTTON_PERMANENT = 111;
    private static final int BUTTON_LEVEL = 112;
    private static final int BUTTON_LEVEL_STYLE = 113;
    private static final int BUTTON_LEVEL_CORNER = 114;
    private static final int BUTTON_LEVEL_SIZE = 115;
    private static final int BUTTON_LEVEL_ONE = 116;
    private static final int BUTTON_LEVEL_OUTLINE = 117;
    private static final int BUTTON_TEXT_GAP = 118;
    private static final int BUTTON_TEXT_OUTLINE = 119;
    private static final int BUTTON_TEXT_SIZE = 120;
    private static final String[] LEVEL_NAMES = { "name", "icon", "hidden" };
    private static final int SORT_TIME = 1;
    private static final int SORT_LEVEL = 2;
    private static final String[] SORT_NAMES = { "added", "time", "level" };
    private static final String[] CORNER_NAMES = { "top_left", "top_right", "bottom_left", "bottom_right", "middle" };

    private final Map<String, GuiButton[][]> groups = new LinkedHashMap<>();
    private final GuiSlider spacingSlider;
    private final GuiSlider pulseSlider;
    private final GuiSlider textGapSlider;

    StatusEffectsSection(int leftX, int rightX, int buttonWidth, int resetWidth) {
        super(BUTTON_RESET, resetWidth);
        spacingSlider = addSlider(
            BUTTON_SPACING,
            rightX,
            buttonWidth,
            getName(BUTTON_SPACING) + ": ",
            " px",
            StatusEffects.MIN_SPACING,
            StatusEffects.MAX_SPACING,
            DashboardConfig.statusEffectSpacing,
            this);
        pulseSlider = addSlider(
            BUTTON_PULSE,
            rightX,
            buttonWidth,
            "",
            "",
            0,
            StatusEffects.MAX_PULSE_SECONDS / StatusEffects.PULSE_STEP_SECONDS,
            DashboardConfig.statusEffectPulseSeconds / StatusEffects.PULSE_STEP_SECONDS,
            this);
        pulseSlider.displayString = getPulseLabel();
        textGapSlider = addSlider(
            BUTTON_TEXT_GAP,
            leftX,
            buttonWidth,
            getName(BUTTON_TEXT_GAP) + ": ",
            " px",
            StatusEffects.MIN_TEXT_GAP,
            StatusEffects.MAX_TEXT_GAP,
            StatusEffects.getTextGap(),
            this);
        groups.put(
            "dashboard.status_effects.title.shown",
            new GuiButton[][] { pair(BUTTON_BACKGROUND, BUTTON_ICON, leftX, rightX, buttonWidth),
                pair(BUTTON_NAME, BUTTON_TIME, leftX, rightX, buttonWidth),
                { GuiHelpers.button(BUTTON_PERMANENT, leftX, buttonWidth), pulseSlider } });
        groups.put(
            "dashboard.status_effects.title.layout",
            new GuiButton[][] { { GuiHelpers.button(BUTTON_STACK, leftX, buttonWidth), spacingSlider },
                pair(BUTTON_GROUP, BUTTON_SORT, leftX, rightX, buttonWidth),
                { textGapSlider, GuiHelpers.button(BUTTON_TEXT_OUTLINE, rightX, buttonWidth) },
                { GuiHelpers.button(BUTTON_TEXT_SIZE, leftX, buttonWidth) } });
        groups.put(
            "dashboard.status_effects.title.level",
            new GuiButton[][] { pair(BUTTON_LEVEL, BUTTON_LEVEL_STYLE, leftX, rightX, buttonWidth),
                pair(BUTTON_LEVEL_ONE, BUTTON_LEVEL_CORNER, leftX, rightX, buttonWidth),
                pair(BUTTON_LEVEL_SIZE, BUTTON_LEVEL_OUTLINE, leftX, rightX, buttonWidth) });
        updateButtons();
        // Creating the sliders counts as a change
        changed = false;
    }

    private static GuiButton[] pair(int leftId, int rightId, int leftX, int rightX, int width) {
        return new GuiButton[] { GuiHelpers.button(leftId, leftX, width), GuiHelpers.button(rightId, rightX, width) };
    }

    /** The rows of each group by the lang key of its title, in order. */
    Map<String, GuiButton[][]> getGroups() {
        return groups;
    }

    private void updateButtons() {
        for (GuiButton[][] rows : groups.values()) {
            for (GuiButton[] row : rows) {
                for (GuiButton button : row) {
                    updateButton(button);
                }
            }
        }
        resetButton.enabled = !isDefault();
    }

    private static void updateButton(GuiButton button) {
        if (button.id == BUTTON_TEXT_GAP) {
            button.enabled = DashboardConfig.statusEffectIcon && isTextShown();
        } else if (button.id == BUTTON_TEXT_OUTLINE) {
            button.displayString = getName(button.id) + ": "
                + GuiHelpers.getOnOff(DashboardConfig.statusEffectTextOutline);
            button.enabled = isTextShown();
        } else if (button.id == BUTTON_TEXT_SIZE) {
            button.displayString = getName(button.id) + ": " + StatusEffects.getTextSize() + "%";
            button.enabled = isTextShown();
        } else if (button.id == BUTTON_STACK) {
            String stack = DashboardConfig.statusEffectHorizontal ? "horizontal" : "vertical";
            button.displayString = getName(button.id) + ": "
                + StatCollector.translateToLocal("dashboard.status_effects.stack." + stack);
        } else if (button.id == BUTTON_GROUP) {
            button.displayString = getName(button.id) + ": " + GuiHelpers.getOnOff(DashboardConfig.statusEffectGroup);
        } else if (button.id == BUTTON_PERMANENT) {
            String permanent = DashboardConfig.statusEffectPermanent ? "show" : "hide";
            button.displayString = getName(button.id) + ": "
                + StatCollector.translateToLocal("dashboard.status_effects.permanent." + permanent);
        } else if (button.id == BUTTON_SORT) {
            String sort = SORT_NAMES[getSortIndex()];
            button.displayString = getName(button.id) + ": "
                + StatCollector.translateToLocal("dashboard.status_effects.sort." + sort);
        } else if (button.id == BUTTON_LEVEL) {
            button.displayString = getName(button.id) + ": "
                + StatCollector.translateToLocal(
                    "dashboard.status_effects.level." + LEVEL_NAMES[DashboardConfig.statusEffectLevel]);
        } else if (button.id == BUTTON_LEVEL_CORNER) {
            button.displayString = getName(button.id) + ": "
                + StatCollector.translateToLocal(
                    "dashboard.status_effects.level_corner." + CORNER_NAMES[DashboardConfig.statusEffectLevelCorner]);
            button.enabled = StatusEffects.isLevelOnIcon();
        } else if (button.id == BUTTON_LEVEL_ONE) {
            button.displayString = getName(button.id) + ": "
                + GuiHelpers.getOnOff(DashboardConfig.statusEffectShowLevelOne);
            button.enabled = DashboardConfig.statusEffectLevel != StatusEffects.LEVEL_HIDDEN;
        } else if (button.id == BUTTON_LEVEL_OUTLINE) {
            button.displayString = getName(button.id) + ": "
                + GuiHelpers.getOnOff(DashboardConfig.statusEffectLevelOutline);
            button.enabled = StatusEffects.isLevelOnIcon();
        } else if (button.id == BUTTON_LEVEL_SIZE) {
            button.displayString = getName(button.id) + ": " + StatusEffects.getLevelSize() + "%";
            button.enabled = StatusEffects.isLevelOnIcon();
        } else if (button.id == BUTTON_LEVEL_STYLE) {
            String style = DashboardConfig.statusEffectRomanLevel ? "roman" : "plain";
            button.displayString = getName(button.id) + ": "
                + StatCollector.translateToLocal("dashboard.status_effects.level_style." + style);
            button.enabled = DashboardConfig.statusEffectLevel != StatusEffects.LEVEL_HIDDEN;
        } else if (button.id >= BUTTON_BACKGROUND && button.id <= BUTTON_TIME) {
            button.displayString = getName(button.id) + ": " + GuiHelpers.getOnOff(isOn(button.id));
            button.enabled = !isLastShownPart(button.id);
        }
    }

    /** Two settings, so players who sorted by time before keep it. Level wins, like in the sorting. */
    private static int getSortIndex() {
        return DashboardConfig.statusEffectSortByLevel ? SORT_LEVEL
            : DashboardConfig.statusEffectSortByTime ? SORT_TIME : 0;
    }

    private static boolean isTextShown() {
        return DashboardConfig.statusEffectName || DashboardConfig.statusEffectTime;
    }

    private static String getName(int buttonId) {
        String key = switch (buttonId) {
            case BUTTON_BACKGROUND -> "background";
            case BUTTON_ICON -> "icon";
            case BUTTON_NAME -> "name";
            case BUTTON_TIME -> "time";
            case BUTTON_STACK -> "stack";
            case BUTTON_SPACING -> "spacing";
            case BUTTON_GROUP -> "group";
            case BUTTON_SORT -> "sort";
            case BUTTON_PERMANENT -> "permanent";
            case BUTTON_LEVEL -> "level";
            case BUTTON_LEVEL_STYLE -> "level_style";
            case BUTTON_LEVEL_CORNER -> "level_corner";
            case BUTTON_LEVEL_SIZE -> "level_size";
            case BUTTON_LEVEL_ONE -> "level_one";
            case BUTTON_LEVEL_OUTLINE -> "level_outline";
            case BUTTON_TEXT_GAP -> "text_gap";
            case BUTTON_TEXT_OUTLINE -> "text_outline";
            case BUTTON_TEXT_SIZE -> "text_size";
            default -> "pulse";
        };
        return StatCollector.translateToLocal("dashboard.status_effects." + key);
    }

    private static boolean isOn(int buttonId) {
        return switch (buttonId) {
            case BUTTON_BACKGROUND -> DashboardConfig.statusEffectBackground;
            case BUTTON_ICON -> DashboardConfig.statusEffectIcon;
            case BUTTON_NAME -> DashboardConfig.statusEffectName;
            default -> DashboardConfig.statusEffectTime;
        };
    }

    /** Icon, name and time can not all be hidden, or the effects would be empty :<. */
    private static boolean isLastShownPart(int buttonId) {
        if (buttonId == BUTTON_BACKGROUND || !isOn(buttonId)) {
            return false;
        }
        int shown = 0;
        for (int id = BUTTON_ICON; id <= BUTTON_TIME; id++) {
            if (isOn(id)) {
                shown++;
            }
        }
        return shown == 1;
    }

    private static boolean isDefault() {
        return DashboardConfig.statusEffectBackground && DashboardConfig.statusEffectIcon
            && DashboardConfig.statusEffectName
            && DashboardConfig.statusEffectTime
            && !DashboardConfig.statusEffectHorizontal
            && DashboardConfig.statusEffectSpacing == StatusEffects.DEFAULT_SPACING
            && DashboardConfig.statusEffectPulseSeconds == StatusEffects.DEFAULT_PULSE_SECONDS
            && DashboardConfig.statusEffectGroup
            && !DashboardConfig.statusEffectSortByTime
            && !DashboardConfig.statusEffectSortByLevel
            && DashboardConfig.statusEffectPermanent
            && DashboardConfig.statusEffectLevel == StatusEffects.LEVEL_IN_NAME
            && DashboardConfig.statusEffectRomanLevel
            && DashboardConfig.statusEffectLevelCorner == StatusEffects.CORNER_BOTTOM_RIGHT
            && DashboardConfig.statusEffectLevelSize == StatusEffects.MAX_SIZE
            && !DashboardConfig.statusEffectShowLevelOne
            && !DashboardConfig.statusEffectLevelOutline
            && DashboardConfig.statusEffectTextGap == StatusEffects.DEFAULT_TEXT_GAP
            && !DashboardConfig.statusEffectTextOutline
            && DashboardConfig.statusEffectTextSize == StatusEffects.MAX_SIZE;
    }

    @Override
    boolean actionPerformed(GuiButton button) {
        switch (button.id) {
            case BUTTON_BACKGROUND -> DashboardConfig.statusEffectBackground = !DashboardConfig.statusEffectBackground;
            case BUTTON_ICON -> DashboardConfig.statusEffectIcon = !DashboardConfig.statusEffectIcon;
            case BUTTON_NAME -> DashboardConfig.statusEffectName = !DashboardConfig.statusEffectName;
            case BUTTON_TIME -> DashboardConfig.statusEffectTime = !DashboardConfig.statusEffectTime;
            case BUTTON_STACK -> DashboardConfig.statusEffectHorizontal = !DashboardConfig.statusEffectHorizontal;
            case BUTTON_GROUP -> DashboardConfig.statusEffectGroup = !DashboardConfig.statusEffectGroup;
            case BUTTON_SORT -> {
                int sort = GuiHelpers.wrap(getSortIndex() + GuiHelpers.getClickStep(), SORT_NAMES.length);
                DashboardConfig.statusEffectSortByTime = sort == SORT_TIME;
                DashboardConfig.statusEffectSortByLevel = sort == SORT_LEVEL;
            }
            case BUTTON_PERMANENT -> DashboardConfig.statusEffectPermanent = !DashboardConfig.statusEffectPermanent;
            case BUTTON_LEVEL -> DashboardConfig.statusEffectLevel = GuiHelpers
                .wrap(DashboardConfig.statusEffectLevel + GuiHelpers.getClickStep(), StatusEffects.LEVEL_MODES);
            case BUTTON_LEVEL_STYLE -> DashboardConfig.statusEffectRomanLevel = !DashboardConfig.statusEffectRomanLevel;
            case BUTTON_LEVEL_CORNER -> DashboardConfig.statusEffectLevelCorner = GuiHelpers
                .wrap(DashboardConfig.statusEffectLevelCorner + GuiHelpers.getClickStep(), StatusEffects.CORNERS);
            case BUTTON_LEVEL_ONE -> DashboardConfig.statusEffectShowLevelOne = !DashboardConfig.statusEffectShowLevelOne;
            case BUTTON_LEVEL_OUTLINE -> DashboardConfig.statusEffectLevelOutline = !DashboardConfig.statusEffectLevelOutline;
            case BUTTON_TEXT_OUTLINE -> DashboardConfig.statusEffectTextOutline = !DashboardConfig.statusEffectTextOutline;
            case BUTTON_LEVEL_SIZE -> DashboardConfig.statusEffectLevelSize = GuiHelpers
                .nextSize(StatusEffects.getLevelSize(), StatusEffects.MIN_SIZE, StatusEffects.MAX_SIZE);
            case BUTTON_TEXT_SIZE -> DashboardConfig.statusEffectTextSize = GuiHelpers
                .nextSize(StatusEffects.getTextSize(), StatusEffects.MIN_SIZE, StatusEffects.MAX_SIZE);
            case BUTTON_RESET -> {
                DashboardConfig.statusEffectBackground = true;
                DashboardConfig.statusEffectIcon = true;
                DashboardConfig.statusEffectName = true;
                DashboardConfig.statusEffectTime = true;
                DashboardConfig.statusEffectHorizontal = false;
                DashboardConfig.statusEffectGroup = true;
                DashboardConfig.statusEffectSortByTime = false;
                DashboardConfig.statusEffectSortByLevel = false;
                DashboardConfig.statusEffectPermanent = true;
                DashboardConfig.statusEffectLevel = StatusEffects.LEVEL_IN_NAME;
                DashboardConfig.statusEffectRomanLevel = true;
                DashboardConfig.statusEffectLevelCorner = StatusEffects.CORNER_BOTTOM_RIGHT;
                DashboardConfig.statusEffectLevelSize = StatusEffects.MAX_SIZE;
                DashboardConfig.statusEffectShowLevelOne = false;
                DashboardConfig.statusEffectLevelOutline = false;
                DashboardConfig.statusEffectTextOutline = false;
                DashboardConfig.statusEffectTextSize = StatusEffects.MAX_SIZE;
                spacingSlider.setValue(StatusEffects.DEFAULT_SPACING);
                spacingSlider.updateSlider();
                pulseSlider.setValue(StatusEffects.DEFAULT_PULSE_SECONDS / StatusEffects.PULSE_STEP_SECONDS);
                pulseSlider.updateSlider();
                textGapSlider.setValue(StatusEffects.DEFAULT_TEXT_GAP);
                textGapSlider.updateSlider();
            }
            case BUTTON_SPACING, BUTTON_PULSE, BUTTON_TEXT_GAP -> {
                return true;
            }
            default -> {
                return false;
            }
        }
        ConfigurationManager.save(DashboardConfig.class);
        updateButtons();
        return true;
    }

    @Override
    public void onChangeSliderValue(GuiSlider slider) {
        if (slider.id == BUTTON_SPACING) {
            DashboardConfig.statusEffectSpacing = slider.getValueInt();
        } else if (slider.id == BUTTON_TEXT_GAP) {
            DashboardConfig.statusEffectTextGap = slider.getValueInt();
        } else {
            DashboardConfig.statusEffectPulseSeconds = slider.getValueInt() * StatusEffects.PULSE_STEP_SECONDS;
            slider.displayString = getPulseLabel();
        }
        changed = true;
        resetButton.enabled = !isDefault();
    }

    private static String getPulseLabel() {
        int seconds = DashboardConfig.statusEffectPulseSeconds;
        String value = seconds == 0 ? GuiHelpers.getOnOff(false)
            : StatCollector.translateToLocalFormatted("dashboard.status_effects.pulse.seconds", seconds);
        return getName(BUTTON_PULSE) + ": " + value;
    }
}
