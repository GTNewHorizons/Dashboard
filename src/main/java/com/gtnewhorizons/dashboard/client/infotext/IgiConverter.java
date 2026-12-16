package com.gtnewhorizons.dashboard.client.infotext;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.util.EnumChatFormatting;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Turns InGame Info XML lines into Info Text lines. Its tags get the Info Text tag giving the same value, or are kept
 * as they are when there is none, so the editor shows them red instead of hiding them.
 */
@SideOnly(Side.CLIENT)
final class IgiConverter {

    /** What can not be turned into Info Text, written so the editor marks it red, like {igi:if}. */
    private static final String UNSUPPORTED = "igi:";
    /** Its numbered tags count from 0, like potionicon0, ours from 1. */
    private static final Pattern NUMBERED = Pattern.compile(
        "(potioneffect|potionduration|potiondurationticks|potionnegative|potionicon|potionlargeicon|nearbyplayername|nearbyplayerdistance)(\\d+)");
    private static final int MOST_NUMBERED = 10;
    /** A $ before one of these is a § in its text. */
    private static final String DOLLAR_CODES = "0123456789abcdefklmnor";
    /** Its text may escape these with a backslash. */
    private static final Pattern ESCAPED = Pattern.compile("\\\\([<>\\[/\\]\\\\])");

    private static final Map<String, String> TAGS = new HashMap<>();
    private static final Map<Character, EnumChatFormatting> CODES = new HashMap<>();

    static {
        for (EnumChatFormatting formatting : EnumChatFormatting.values()) {
            CODES.put(
                formatting.toString()
                    .charAt(1),
                formatting);
        }
        color(EnumChatFormatting.BLACK, "black");
        color(EnumChatFormatting.DARK_BLUE, "darkblue", "navy");
        color(EnumChatFormatting.DARK_GREEN, "darkgreen");
        color(EnumChatFormatting.DARK_AQUA, "darkaqua", "darkcyan", "turquoise");
        color(EnumChatFormatting.DARK_RED, "darkred");
        color(EnumChatFormatting.DARK_PURPLE, "darkpurple", "purple", "violet");
        color(EnumChatFormatting.GOLD, "gold", "orange");
        color(EnumChatFormatting.GRAY, "gray", "grey", "lightgray", "lightgrey");
        color(EnumChatFormatting.DARK_GRAY, "darkgrey", "darkgray", "charcoal");
        color(EnumChatFormatting.BLUE, "blue", "lightblue", "indigo");
        color(EnumChatFormatting.GREEN, "green", "brightgreen", "lightgreen", "lime");
        color(EnumChatFormatting.AQUA, "aqua", "cyan", "celeste", "diamond");
        color(EnumChatFormatting.RED, "red", "lightred", "salmon");
        color(EnumChatFormatting.LIGHT_PURPLE, "lightpurple", "magenta", "pink");
        color(EnumChatFormatting.YELLOW, "yellow");
        color(EnumChatFormatting.WHITE, "white");
        color(EnumChatFormatting.OBFUSCATED, "obfuscated", "random");
        color(EnumChatFormatting.BOLD, "bold", "b");
        color(EnumChatFormatting.STRIKETHROUGH, "strikethrough", "strike", "s");
        color(EnumChatFormatting.UNDERLINE, "underline", "u");
        color(EnumChatFormatting.ITALIC, "italic", "italics", "i");
        color(EnumChatFormatting.RESET, "reset", "r");

        tag("memory_max * 1048576", "memmax");
        tag("memory_used * 1048576", "memused");
        tag("fps", "fps");
        tag("entities_rendered", "entitiesrendered");
        tag("entities", "entitiestotal");
        tag("loaded_chunks", "loadedchunks");
        tag("server_address", "server");
        tag("ping", "ping");
        tag("icon:ping", "pingicon");

        tag("head_total_light", "light");
        tag("total_light", "lightfeet");
        tag("head_light", "lightnosun");
        tag("light", "lightnosunfeet");
        tag("head_sun_light", "lightsun");
        tag("sun_light", "lightsunfeet");

        tag("gamemode", "gamemode");
        tag("health", "health", "healthpoints");
        tag("max_health", "maxhealth", "maxhealthpoints");
        tag("armor", "armor", "armorpoints");
        tag("food", "foodlevel", "foodpoints");
        tag("saturation", "saturation", "foodsaturation");
        tag("xp_level", "playerlevel");
        tag("username", "username");
        tag("in_water", "inwater", "underwater");
        tag("riding", "riding");
        tag("sneaking", "sneaking");
        tag("sprinting", "sprinting");

        tag("chunk_x", "chunkx");
        tag("chunk_z", "chunkz");
        tag("in_chunk_x", "chunkoffsetx");
        tag("in_chunk_z", "chunkoffsetz");
        tag("exact_x", "x", "xr");
        tag("eye_y", "y", "yr");
        tag("exact_y", "yfeet", "yfeetr");
        tag("exact_z", "z", "zr");
        tag("x", "xi");
        tag("eye_y|floor", "yi");
        tag("y", "yfeeti");
        tag("z", "zi");
        tag("speed", "speed");
        tag("speed_x", "speedx");
        tag("speed_y", "speedy");
        tag("speed_z", "speedz");
        tag("horizontal_speed", "speedxz");
        tag("yaw", "direction");
        tag("facing_name", "roughdirection");
        tag("fine_facing_name", "finedirection");
        tag("facing_short", "abrroughdirection");
        tag("fine_facing_short", "abrfinedirection");

        tag("mount_health", "horsehealth");
        tag("mount_max_health", "horsemaxhealth");

        tag("day", "day");
        tag("time_24", "mctime24", "mctime");
        tag("time_12", "mctime12");
        tag("real_time", "rltime24", "rltime");

        tag("difficulty", "difficulty");
        tag("dimension", "dimension");
        tag("dimension_id", "dimensionid");
        tag("biome", "biome");
        tag("biome_id", "biomeid");
        tag("rainfall > 0", "biomeprecipitation");
        tag("is_day", "daytime");
        tag("raining", "raining");
        tag("thundering", "thundering");
        tag("snowing", "snowing");
        // Swamps always count for it, like their witch huts
        tag("slime_chunk or biome_id == 6", "slimes");
        tag("biome_temperature * 100", "temperature");
        tag("temperature * 100", "localtemperature");
        tag("rainfall * 100", "humidity");

        tag("held_name", "equippedname");
        tag("held_count", "equippedquantity");
        tag("held_durability", "equippeddamageleft");
        tag("held_max_durability", "equippedmaxdamage");
        tag("icon:held", "equippedicon", "equippedlargeicon");
        for (String armor : new String[] { "helmet", "chestplate", "leggings", "boots" }) {
            tag(armor + "_durability", armor + "damageleft");
            tag(armor + "_max_durability", armor + "maxdamage");
            tag("icon:" + armor, armor + "icon", armor + "largeicon");
        }
    }

    private IgiConverter() {}

    private static void color(EnumChatFormatting formatting, String... names) {
        tag(InfoTextColors.getName(formatting), names);
    }

    private static void tag(String ours, String... names) {
        for (String name : names) {
            TAGS.put(name, ours);
        }
    }

    /** One of its lines as an Info Text line. */
    static String convertLine(List<IgiFile.Value> values) {
        StringBuilder line = new StringBuilder();
        for (IgiFile.Value value : values) {
            line.append(convertValue(value));
        }
        return line.toString();
    }

    private static String convertValue(IgiFile.Value value) {
        return switch (value.type) {
            case "str" -> convertText(value.text);
            case "num" -> escape(value.text.trim());
            case "var" -> "{" + findTag(value.text.trim()) + "}";
            case "icon" -> convertIcon(value.values);
            default -> "{" + UNSUPPORTED + value.type + "}";
        };
    }

    /** Text with its {tags}, $ codes and escapes, which can stand in a line as it is. */
    private static String convertText(String text) {
        String plain = ESCAPED.matcher(text)
            .replaceAll("$1");
        StringBuilder converted = new StringBuilder();
        int index = 0;
        while (index < plain.length()) {
            char current = plain.charAt(index);
            char next = index + 1 < plain.length() ? plain.charAt(index + 1) : ' ';
            int close = current == '{' ? plain.indexOf('}', index) : -1;
            if (close > index + 1) {
                converted.append('{')
                    .append(findTag(plain.substring(index + 1, close)))
                    .append('}');
                index = close + 1;
            } else if (current == '$' && DOLLAR_CODES.indexOf(next) >= 0) {
                converted.append(InfoTextColors.getTag(CODES.get(next)));
                index += 2;
            } else {
                converted.append(escape(String.valueOf(current)));
                index++;
            }
        }
        return converted.toString();
    }

    /**
     * An item by its id, and its meta when given. Its pictures from .png files have no Info Text icon. Items of mods
     * that are not installed are left out, like it draws nothing for them.
     */
    private static String convertIcon(List<IgiFile.Value> values) {
        boolean isItem = (values.size() == 1 || values.size() == 2) && values.get(0).text != null
            && !values.get(0).text.endsWith(".png")
            && (values.size() == 1 || values.get(1).text != null);
        if (!isItem) {
            return "{" + UNSUPPORTED + "icon}";
        }
        String name = values.get(0).text.trim();
        if (values.size() == 2) {
            name += ":" + values.get(1).text.trim();
        }
        return InfoTextLine.findIcon(name) != null ? "{icon:" + name + "}" : "";
    }

    /** The Info Text tag for one of its tag names, or the name itself when there is none. */
    static String findTag(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        String ours = TAGS.get(lower);
        if (ours != null) {
            return ours;
        }
        Matcher numbered = NUMBERED.matcher(lower);
        if (!numbered.matches() || numbered.group(2)
            .length() > 2) {
            return name;
        }
        int number = Integer.parseInt(numbered.group(2)) + 1;
        if (number > MOST_NUMBERED) {
            return name;
        }
        String effect = "effect_" + number;
        String player = "nearby_player_" + number;
        return switch (numbered.group(1)) {
            case "potioneffect" -> effect + "_name";
            case "potionduration" -> effect + "_time|time";
            case "potiondurationticks" -> effect + "_time * 20";
            case "potionnegative" -> effect + "_bad";
            case "potionicon", "potionlargeicon" -> "icon:" + effect;
            case "nearbyplayername" -> player + "_name";
            default -> player + "_distance";
        };
    }

    /** Braces in its plain text are not parts in Info Text. */
    private static String escape(String text) {
        return text.replace("{", "\\{")
            .replace("}", "\\}");
    }
}
