package com.gtnewhorizons.dashboard.client.infotext;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.util.EnumChatFormatting;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The colors and styles lines can use, like {dark_red} or {bold}, named after Minecraft's own. */
@SideOnly(Side.CLIENT)
public final class InfoTextColors {

    private static final Map<String, EnumChatFormatting> BY_NAME = new LinkedHashMap<>();

    static {
        for (EnumChatFormatting formatting : EnumChatFormatting.values()) {
            BY_NAME.put(
                formatting.name()
                    .toLowerCase(Locale.ROOT),
                formatting);
        }
    }

    private InfoTextColors() {}

    /** Null when the name is no color or style. */
    public static EnumChatFormatting find(String name) {
        return BY_NAME.get(name);
    }

    /** Colors first, then styles, then reset, like Minecraft lists them. */
    public static Collection<String> getNames() {
        return Collections.unmodifiableCollection(BY_NAME.keySet());
    }
}
