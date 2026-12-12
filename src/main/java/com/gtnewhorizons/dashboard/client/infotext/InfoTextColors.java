package com.gtnewhorizons.dashboard.client.infotext;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.util.EnumChatFormatting;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The colors and styles lines can use, like {dark_red} or {bold}, named after Minecraft's own. */
@SideOnly(Side.CLIENT)
public final class InfoTextColors {

    private static final Map<String, EnumChatFormatting> BY_NAME = new HashMap<>();

    static {
        for (EnumChatFormatting formatting : EnumChatFormatting.values()) {
            BY_NAME.put(getName(formatting), formatting);
        }
    }

    private InfoTextColors() {}

    public static String getName(EnumChatFormatting formatting) {
        return formatting.name()
            .toLowerCase(Locale.ROOT);
    }

    /** Null when the name is no color or style. */
    public static EnumChatFormatting find(String name) {
        return BY_NAME.get(name);
    }

    /** How it is written in a line, like {dark_red}. */
    public static String getTag(EnumChatFormatting formatting) {
        return "{" + getName(formatting) + "}";
    }

    public static String getTooltipKey(EnumChatFormatting formatting) {
        String kind = formatting == EnumChatFormatting.RESET ? "reset"
            : formatting.isFancyStyling() ? "style" : "color";
        return "dashboard.info_text." + kind;
    }
}
