package com.gtnewhorizons.dashboard.client;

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
    private static final String[] LEVEL_NAMES = { "name", "icon", "hidden" };
    private static final int SORT_TIME = 1;
    private static final int SORT_LEVEL = 2;
    private static final String[] SORT_NAMES = { "added", "time", "level" };
    private static final String[] CORNER_NAMES = { "top_left", "top_right", "bottom_left", "bottom_right", "middle" };

    private final GuiButton[][] rows;
    private final GuiSlider spacingSlider;
    private final GuiSlider pulseSlider;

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
        GuiButton[] leftColumn = buttons(
            leftX,
            buttonWidth,
            BUTTON_BACKGROUND,
            BUTTON_ICON,
            BUTTON_NAME,
            BUTTON_TIME,
            BUTTON_PERMANENT,
            BUTTON_LEVEL,
            BUTTON_LEVEL_CORNER,
            BUTTON_LEVEL_ONE);
        GuiButton[] rightColumn = { GuiHelpers.button(BUTTON_STACK, rightX, buttonWidth),
            GuiHelpers.button(BUTTON_GROUP, rightX, buttonWidth), GuiHelpers.button(BUTTON_SORT, rightX, buttonWidth),
            spacingSlider, pulseSlider, GuiHelpers.button(BUTTON_LEVEL_STYLE, rightX, buttonWidth),
            GuiHelpers.button(BUTTON_LEVEL_SIZE, rightX, buttonWidth),
            GuiHelpers.button(BUTTON_LEVEL_OUTLINE, rightX, buttonWidth) };
        rows = new GuiButton[Math.max(leftColumn.length, rightColumn.length)][];
        for (int row = 0; row < rows.length; row++) {
            if (row >= rightColumn.length) {
                rows[row] = new GuiButton[] { leftColumn[row] };
            } else if (row >= leftColumn.length) {
                rows[row] = new GuiButton[] { rightColumn[row] };
            } else {
                rows[row] = new GuiButton[] { leftColumn[row], rightColumn[row] };
            }
        }
        updateButtons();
        // Creating the sliders counts as a change
        changed = false;
    }

    private static GuiButton[] buttons(int x, int width, int... ids) {
        GuiButton[] buttons = new GuiButton[ids.length];
        for (int i = 0; i < ids.length; i++) {
            buttons[i] = GuiHelpers.button(ids[i], x, width);
        }
        return buttons;
    }

    /** Each row holds a left and a right button, or one where a column is shorter. */
    GuiButton[][] getRows() {
        return rows;
    }

    private void updateButtons() {
        for (GuiButton[] row : rows) {
            for (GuiButton button : row) {
                updateButton(button);
            }
        }
        resetButton.enabled = !isDefault();
    }

    private static void updateButton(GuiButton button) {
        if (button.id == BUTTON_STACK) {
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
            && DashboardConfig.statusEffectLevelSize == StatusEffects.MAX_LEVEL_SIZE
            && !DashboardConfig.statusEffectShowLevelOne
            && !DashboardConfig.statusEffectLevelOutline;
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
            case BUTTON_LEVEL_SIZE -> DashboardConfig.statusEffectLevelSize = GuiHelpers
                .nextSize(StatusEffects.getLevelSize(), StatusEffects.MIN_LEVEL_SIZE, StatusEffects.MAX_LEVEL_SIZE);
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
                DashboardConfig.statusEffectLevelSize = StatusEffects.MAX_LEVEL_SIZE;
                DashboardConfig.statusEffectShowLevelOne = false;
                DashboardConfig.statusEffectLevelOutline = false;
                spacingSlider.setValue(StatusEffects.DEFAULT_SPACING);
                spacingSlider.updateSlider();
                pulseSlider.setValue(StatusEffects.DEFAULT_PULSE_SECONDS / StatusEffects.PULSE_STEP_SECONDS);
                pulseSlider.updateSlider();
            }
            case BUTTON_SPACING, BUTTON_PULSE -> {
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
