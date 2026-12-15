package com.gtnewhorizons.dashboard.client;

import net.minecraft.client.Minecraft;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** An {@link IconButton} that looks greyed while off, like {@link ToggleButton}, but can still be clicked. */
@SideOnly(Side.CLIENT)
final class IconToggleButton extends IconButton {

    IconToggleButton(int id, int x, int y, int width, int icon, boolean on) {
        super(id, x, y, width, GuiHelpers.BUTTON_HEIGHT, icon);
        enabled = on;
    }

    /** Vanilla ignores clicks on disabled buttons. */
    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        return GuiHelpers.isMouseOver(this, mouseX, mouseY);
    }
}
