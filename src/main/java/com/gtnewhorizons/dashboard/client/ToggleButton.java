package com.gtnewhorizons.dashboard.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A button that looks pressed (greyed) while off, but can still be clicked to switch it back. */
@SideOnly(Side.CLIENT)
final class ToggleButton extends GuiButton {

    /** Placed later by its row. */
    ToggleButton(int id, int width, String text) {
        super(id, 0, 0, width, GuiHelpers.BUTTON_HEIGHT, text);
    }

    void setOn(boolean on) {
        enabled = on;
    }

    /** Vanilla ignores clicks on disabled buttons. */
    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        return GuiHelpers.isMouseOver(this, mouseX, mouseY);
    }
}
