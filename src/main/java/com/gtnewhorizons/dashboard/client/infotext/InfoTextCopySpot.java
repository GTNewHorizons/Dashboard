package com.gtnewhorizons.dashboard.client.infotext;

import com.gtnewhorizons.dashboard.api.HudBounds;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** What a click would copy, without its colors, and where it is on the screen. */
@SideOnly(Side.CLIENT)
public final class InfoTextCopySpot {

    public final String text;
    public final HudBounds bounds;

    InfoTextCopySpot(String text, HudBounds bounds) {
        this.text = text;
        this.bounds = bounds;
    }
}
