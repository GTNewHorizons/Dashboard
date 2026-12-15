package com.gtnewhorizons.dashboard.client.infotext;

import net.minecraft.util.StatCollector;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Something written wrong in a line. */
@SideOnly(Side.CLIENT)
final class InfoTextMistake {

    private final String key;
    private final String detail;

    InfoTextMistake(String key) {
        this(key, "");
    }

    InfoTextMistake(String key, String detail) {
        this.key = key;
        this.detail = detail;
    }

    String getKey() {
        return key;
    }

    String getText() {
        return StatCollector.translateToLocalFormatted("dashboard.info_text.mistake." + key, detail);
    }
}
