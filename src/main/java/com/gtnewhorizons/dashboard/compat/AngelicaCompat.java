package com.gtnewhorizons.dashboard.compat;

import com.gtnewhorizons.angelica.api.font.FontFormatting;

import cpw.mods.fml.common.ModAPIManager;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Angelica's extra font codes, like hex colors and gradients. Its classes are only touched after checking it is loaded
 * with its font API, which older versions do not have.
 */
@SideOnly(Side.CLIENT)
public final class AngelicaCompat {

    private static Boolean hasFontApi;

    private AngelicaCompat() {}

    public static boolean hasFontApi() {
        if (hasFontApi == null) {
            hasFontApi = Mods.ANGELICA.isModLoaded() && ModAPIManager.INSTANCE.hasAPI("angelica|font");
        }
        return hasFontApi;
    }

    public static boolean isSupported(char code) {
        return hasFontApi() && FontFormatting.isSupported(code);
    }

    public static String hexColor(int rgb) {
        return FontFormatting.hexColor(rgb);
    }

    public static String gradient(int fromRgb, int toRgb) {
        return FontFormatting.gradient(fromRgb, toRgb);
    }
}
