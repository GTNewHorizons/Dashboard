package com.gtnewhorizons.dashboard.client.infotext;

import com.gtnewhorizons.dashboard.api.HudBounds;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** What a click would copy or run, and where it is on the screen. */
@SideOnly(Side.CLIENT)
public final class InfoTextClickSpot {

    public final String text;
    /** Null for a value to copy. */
    public final String command;
    public final HudBounds bounds;

    InfoTextClickSpot(String text, String command, HudBounds bounds) {
        this.text = text;
        this.command = command;
        this.bounds = bounds;
    }
}
