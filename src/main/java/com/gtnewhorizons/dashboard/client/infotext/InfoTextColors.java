package com.gtnewhorizons.dashboard.client.infotext;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.util.EnumChatFormatting;

import com.gtnewhorizons.dashboard.compat.AngelicaCompat;

import cpw.mods.fml.client.config.GuiUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The colors and styles lines can use: Minecraft's own, like {dark_red} or {bold}, and Angelica's, like {#FF8800},
 * {gradient #FF0000 #00FF00} or {rainbow}. Without Angelica drawing them, hex colors and gradients turn into the
 * closest Minecraft color and the rest are left out.
 */
@SideOnly(Side.CLIENT)
public final class InfoTextColors {

    private static final Map<String, EnumChatFormatting> BY_NAME = new HashMap<>();
    private static final String VANILLA_COLOR_CODES = "0123456789abcdef";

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

    /** How it is written in a line, like {dark_red}. */
    public static String getTag(EnumChatFormatting formatting) {
        return "{" + getName(formatting) + "}";
    }

    public static String getTooltipKey(EnumChatFormatting formatting) {
        String kind = formatting == EnumChatFormatting.RESET ? "reset"
            : formatting.isFancyStyling() ? "style" : "color";
        return "dashboard.info_text." + kind;
    }

    /** The RGB color of one word in a color part, like red or #FF8800. Null for styles and other words. */
    static Integer getRgb(String word) {
        EnumChatFormatting formatting = BY_NAME.get(word);
        if (formatting != null) {
            return formatting.isColor() ? GuiUtils.getColorCode(formatting.getFormattingCode(), true) : null;
        }
        return readHex(word);
    }

    /**
     * Null when the part is no color or style. Angelica's ones still work without it, through their fallback, but are
     * marked as mistakes so the line can be fixed.
     */
    static Code read(String part) {
        Code code = readCode(part);
        if (code != null && code.needs != 0 && !AngelicaCompat.hasFontApi()) {
            String key = code.fallback.isEmpty() ? "needs_angelica" : "needs_angelica_color";
            code.warning = new InfoTextMistake(key, "{" + part + "}");
        }
        return code;
    }

    private static Code readCode(String part) {
        EnumChatFormatting formatting = BY_NAME.get(part);
        if (formatting != null) {
            return new Code(null, (char) 0, formatting.toString(), !formatting.isFancyStyling());
        }
        if (part.startsWith("#")) {
            Integer rgb = readHex(part);
            return rgb != null ? hexColor(rgb) : Code.broken(new InfoTextMistake("bad_hex", part));
        }
        if (InfoTextLine.startsWithWord(part, "gradient")) {
            return readGradient(
                part.substring("gradient".length())
                    .trim());
        }
        // Only with a color, since lines already have a shadow
        if (part.startsWith("shadow ")) {
            return readShadow(
                part.substring("shadow".length())
                    .trim());
        }
        return switch (part) {
            case "rainbow" -> angelicaOnly('q', true);
            case "wave" -> angelicaOnly('z', false);
            case "upside_down" -> angelicaOnly('v', false);
            default -> null;
        };
    }

    private static Code hexColor(int rgb) {
        String code = AngelicaCompat.hasFontApi() ? AngelicaCompat.hexColor(rgb) : null;
        return new Code(code, 'x', getClosestVanilla(rgb), true);
    }

    /** Two colors after the word, like #FF0000 #0000FF. */
    private static Code readGradient(String colors) {
        String[] typed = colors.split(" +");
        if (typed.length != 2) {
            return Code.broken(new InfoTextMistake("bad_gradient"));
        }
        Integer from = readHex(typed[0]);
        Integer to = readHex(typed[1]);
        if (from == null || to == null) {
            return Code.broken(new InfoTextMistake("bad_hex", from == null ? typed[0] : typed[1]));
        }
        String code = AngelicaCompat.hasFontApi() ? AngelicaCompat.gradient(from, to) : null;
        return new Code(code, 'g', getClosestVanilla(from), true);
    }

    /** The shadow in the color after the word. */
    private static Code readShadow(String color) {
        Integer rgb = readHex(color);
        if (rgb == null) {
            return Code.broken(new InfoTextMistake("bad_hex", color));
        }
        String code = AngelicaCompat.hasFontApi() ? "§u" + AngelicaCompat.hexColor(rgb) : null;
        return new Code(code, 'u', "", false);
    }

    private static Code angelicaOnly(char letter, boolean color) {
        return new Code("§" + letter, letter, "", color);
    }

    /** Null unless written like #FF8800. */
    private static Integer readHex(String typed) {
        if (typed.length() != 7 || typed.charAt(0) != '#') {
            return null;
        }
        try {
            return Integer.parseInt(typed.substring(1), 16);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** The Minecraft color nearest to the RGB color, as its code. */
    private static String getClosestVanilla(int rgb) {
        char closest = 'f';
        int closestDistance = Integer.MAX_VALUE;
        for (char code : VANILLA_COLOR_CODES.toCharArray()) {
            int vanilla = GuiUtils.getColorCode(code, true);
            int red = (rgb >> 16 & 0xFF) - (vanilla >> 16 & 0xFF);
            int green = (rgb >> 8 & 0xFF) - (vanilla >> 8 & 0xFF);
            int blue = (rgb & 0xFF) - (vanilla & 0xFF);
            int distance = red * red + green * green + blue * blue;
            if (distance < closestDistance) {
                closest = code;
                closestDistance = distance;
            }
        }
        return "§" + closest;
    }

    /** What a color part writes into the line: Angelica's code while it is drawn, otherwise the fallback. */
    static final class Code {

        /** Null when only the fallback can be used. */
        private final String angelica;
        /** The code letter Angelica must draw for its code to be used. */
        private final char needs;
        private final String fallback;
        private final boolean startsOver;
        private final InfoTextMistake mistake;
        /** A mistake that still leaves the fallback working. */
        private InfoTextMistake warning;

        private Code(String angelica, char needs, String fallback, boolean startsOver) {
            this(angelica, needs, fallback, startsOver, null);
        }

        private Code(String angelica, char needs, String fallback, boolean startsOver, InfoTextMistake mistake) {
            this.angelica = angelica;
            this.needs = needs;
            this.fallback = fallback;
            this.startsOver = startsOver;
            this.mistake = mistake;
        }

        private static Code broken(InfoTextMistake mistake) {
            return new Code(null, (char) 0, "", false, mistake);
        }

        /** Asked each time it is drawn, since Angelica's settings can change. */
        String get() {
            return angelica != null && AngelicaCompat.isSupported(needs) ? angelica : fallback;
        }

        boolean startsOver() {
            return startsOver;
        }

        boolean isBroken() {
            return mistake != null;
        }

        InfoTextMistake getMistake() {
            return mistake;
        }

        /** Null unless it needs Angelica, which is missing. */
        InfoTextMistake getWarning() {
            return warning;
        }
    }
}
