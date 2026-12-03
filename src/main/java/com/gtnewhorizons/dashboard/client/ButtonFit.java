package com.gtnewhorizons.dashboard.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Fits button labels, like longer translations: the button grows, or the label is cut with "...". */
@SideOnly(Side.CLIENT)
final class ButtonFit {

    static final int TEXT_PADDING = 6;

    private ButtonFit() {}

    /** The default width, or wider when the label needs more room. */
    static int getWidth(String label, int defaultWidth) {
        return Math.max(defaultWidth, getFont().getStringWidth(label) + TEXT_PADDING * 2);
    }

    /** Fits the widest label, so a button whose label changes keeps its size. */
    static int getWidth(int defaultWidth, String... labels) {
        int width = defaultWidth;
        for (String label : labels) {
            width = getWidth(label, width);
        }
        return width;
    }

    /** Grow: the button widens to fit. Otherwise a too long label is cut with "...". */
    static void setLabel(GuiButton button, String label, boolean grow) {
        if (grow) {
            button.width = getWidth(label, button.width);
            button.displayString = label;
        } else {
            button.displayString = cut(label, button.width);
        }
    }

    static String cut(String label, int buttonWidth) {
        return GuiHelpers.fitToWidth(getFont(), label, buttonWidth - TEXT_PADDING * 2);
    }

    private static FontRenderer getFont() {
        return Minecraft.getMinecraft().fontRenderer;
    }
}
