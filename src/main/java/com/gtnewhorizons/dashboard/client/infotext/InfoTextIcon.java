package com.gtnewhorizons.dashboard.client.infotext;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** An item or effect drawn in a line at half size, in the room left for it in the text. */
@SideOnly(Side.CLIENT)
public interface InfoTextIcon {

    void draw(int x, int y);
}
