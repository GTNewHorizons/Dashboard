package com.gtnewhorizons.dashboard.client.infotext;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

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
    /** What it reads as a number, like 12 or -1.5. */
    private static final Pattern WHOLE_OR_DECIMAL = Pattern.compile("-?\\d+(\\.\\d+)?");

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
        tag("memory_allocated * 1048576", "memtotal");
        tag("(memory_allocated - memory_used) * 1048576", "memfree");
        tag("resource_pack", "resourcepack");
        tag("fps", "fps");
        tag("entities_rendered", "entitiesrendered");
        tag("entities", "entitiestotal");
        tag("loaded_chunks", "loadedchunks");
        tag("server_address", "server", "servername");
        tag("server_ip", "serverip");
        tag("server_port", "serverport");
        tag("ping", "ping");
        tag("icon:ping", "pingicon");

        tag("head_total_light", "light");
        tag("total_light", "lightfeet");
        tag("head_light", "lightnosun");
        tag("light", "lightnosunfeet");
        tag("head_sun_light", "lightsun");
        tag("sun_light", "lightsunfeet");

        tag("gamemode", "gamemode");
        tag("gamemode_id", "gamemodeid");
        tag("health", "health", "healthpoints");
        tag("max_health", "maxhealth", "maxhealthpoints");
        tag("armor", "armor", "armorpoints");
        tag("food", "foodlevel", "foodpoints");
        tag("20", "maxfoodlevel", "maxfoodpoints");
        tag("saturation", "saturation", "foodsaturation");
        tag("exhaustion", "exhaustion", "foodexhaustion");
        tag("air_ticks", "airticks");
        tag("300", "maxairticks");
        tag("xp_level", "playerlevel");
        tag("xp_this_level", "xpthislevel");
        tag("xp_until_next", "xpuntilnext");
        tag("xp_cap", "xpcap");
        tag("score", "score");
        tag("alive", "alive");
        tag("burning", "burning");
        tag("wet", "wet");
        tag("eating", "eating");
        tag("invisible", "invisible");
        tag("invulnerable", "invulnerable");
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
        tag("compass", "directionhud");

        tag("mount_health", "horsehealth");
        tag("mount_max_health", "horsemaxhealth");
        tag("riding_horse", "ridinghorse");
        tag("mount_speed", "horsespeed");
        tag("mount_jump", "horsejumpstrength", "horsejumpstr");

        tag("day", "day");
        tag("time_24", "mctime24", "mctime");
        tag("time_12", "mctime12");
        tag("real_time", "rltime24", "rltime");
        tag("real_time_12", "rltime12");
        tag("hour", "mctimeh");
        tag("minute", "mctimem");
        tag("world_age|time", "worldtimetotal");

        tag("difficulty", "difficulty");
        tag("difficulty_id", "difficultyid");
        tag("hardcore", "hardcore");
        tag("server_name", "worldname");
        // Minecraft never fills in the size, so it always showed 0 there too
        tag("0", "worldsize", "worldsizemb");
        tag("dimension", "dimension");
        tag("dimension_id", "dimensionid");
        tag("biome", "biome");
        tag("biome_id", "biomeid");
        tag("rainfall > 0", "biomeprecipitation");
        tag("is_day", "daytime");
        tag("raining", "raining");
        tag("thundering", "thundering");
        tag("snowing", "snowing");
        tag("next_rain", "nextrain");
        // Swamps always count for it, like their witch huts
        tag("slime_chunk or biome_id == 6", "slimes");
        tag("seed", "seed");
        tag("biome_temperature * 100", "temperature");
        tag("temperature * 100", "localtemperature");
        tag("rainfall * 100", "humidity");

        tag("look_name", "mouseovername");
        tag("look_id", "mouseoveruniquename");
        tag("look_number_id", "mouseoverid");
        tag("look_meta", "mouseovermetadata");
        // Its weak power is what reaches the block, its strong power what the block gives off
        tag("look_power", "mouseoverpowerweak");
        tag("look_strong_power", "mouseoverpowerinput");
        tag("look_power_out", "mouseoverpowerstrong");

        item("held", "equipped");
        tag("held_total", "equippedquantity");
        for (String armor : new String[] { "helmet", "chestplate", "leggings", "boots" }) {
            item(armor, armor);
            // It counts the worn piece too, so 1 unless the slot is empty
            tag("min(1, " + armor + "_number_id)", armor + "quantity");
        }

        tag("bloodmagic:lp|separators", "bmlp", "bmcurrentlp");
        tag("bloodmagic:lp", "bmlpnum", "bmcurrentlpnum");
        tag("bloodmagic:max_lp|separators", "bmmaxlp", "bmmaximumlp");
        tag("bloodmagic:max_lp", "bmmaxlpnum", "bmmaximumlpnum");
        tag("gregtech:new_ore_gen", "gtnewore", "gtneworegenpattern");
        tag("thaumcraft:warp_total", "tcwarptotal");
        tag("thaumcraft:warp_permanent", "tcwarpperm");
        tag("thaumcraft:warp_sticky", "tcwarpsticky");
        tag("thaumcraft:warp_temporary", "tcwarptemp");
        tag("thaumcraft:warp_equipped", "tcwarpequipped");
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

    private static void item(String ours, String name) {
        tag(ours + "_name", name + "name");
        tag(ours + "_id", name + "uniquename");
        tag(ours + "_number_id", name + "itemid");
        tag(ours + "_meta", name + "itemmeta");
        tag(ours + "_durability", name + "damageleft");
        tag(ours + "_max_durability", name + "maxdamage");
        tag(ours + "_max_durability - " + ours + "_durability", name + "damage");
        tag("icon:" + ours, name + "icon", name + "largeicon");
    }

    /** One of its lines as an Info Text line. */
    static String convertLine(List<IgiFile.Value> values) {
        return toText(values);
    }

    private static String toText(List<IgiFile.Value> values) {
        StringBuilder text = new StringBuilder();
        for (IgiFile.Value value : values) {
            text.append(toText(value));
        }
        return text.toString();
    }

    /** A value as it shows in a line. */
    private static String toText(IgiFile.Value value) {
        List<IgiFile.Value> inside = value.values;
        try {
            return switch (value.type) {
                case "str" -> convertText(value.text);
                case "num" -> escape(value.text.trim());
                case "var" -> getTagText(value.text.trim());
                case "icon" -> convertIcon(inside);
                case "concat" -> toText(inside);
                case "if" -> convertIf(inside);
                case "op" -> convertOperation(inside);
                case "max", "min" -> inside.size() == 4 ? convertPick(value) : "{" + toMaths(value) + "}";
                case "round" -> convertRound(inside);
                case "trans" -> convertTranslation(inside);
                default -> "{" + toMaths(value) + "}";
            };
        } catch (NoInfoText e) {
            return "{" + UNSUPPORTED + e.type + "}";
        }
    }

    /**
     * {@code <if>} with a check, its text, and maybe the text otherwise. With only one value it never shows in IGI,
     * which files use to switch a line off.
     */
    private static String convertIf(List<IgiFile.Value> inside) {
        if (inside.size() == 1) {
            return "";
        }
        if (inside.size() != 2 && inside.size() != 3) {
            throw new NoInfoText("if");
        }
        String otherwise = inside.size() == 3 ? toText(inside.get(2)) : "";
        return "{if " + toMaths(inside.get(0))
            + "}"
            + toText(inside.get(1))
            + (otherwise.isEmpty() ? "" : "{else}" + otherwise)
            + "{end_if}";
    }

    /**
     * {@code <op>}: its comparison, the value, the values to compare with, then a text for each, and maybe one for
     * none. The first match wins, like a chain of ifs.
     */
    private static String convertOperation(List<IgiFile.Value> inside) {
        String operator = inside.size() > 1 && inside.get(0).text != null ? switch (inside.get(0).text.trim()
            .toLowerCase(Locale.ROOT)) {
            case "gt" -> ">";
            case "lt" -> "<";
            case "ge" -> ">=";
            case "le" -> "<=";
            case "eq" -> "==";
            case "ne" -> "!=";
            default -> null;
        } : null;
        if (operator == null) {
            throw new NoInfoText("op");
        }
        String base = toOperand(inside.get(1));
        int count = (inside.size() - 2) / 2;
        StringBuilder converted = new StringBuilder();
        for (int i = 0; i < count; i++) {
            converted.append(i == 0 ? "{if " : "{else_if ")
                .append(base)
                .append(' ')
                .append(operator)
                .append(' ')
                .append(toOperand(inside.get(2 + i)))
                .append('}')
                .append(toText(inside.get(2 + count + i)));
        }
        String none = inside.size() % 2 == 1 ? toText(inside.get(inside.size() - 1)) : "";
        if (count == 0) {
            return none;
        }
        return converted + (none.isEmpty() ? "" : "{else}" + none) + "{end_if}";
    }

    /** {@code <max>} or {@code <min>} with four values picks the third when the first wins, else the fourth. */
    private static String convertPick(IgiFile.Value value) {
        List<IgiFile.Value> inside = value.values;
        String operator = value.type.equals("max") ? " > " : " < ";
        return "{if " + toOperand(inside.get(0))
            + operator
            + toOperand(inside.get(1))
            + "}"
            + toText(inside.get(2))
            + "{else}"
            + toText(inside.get(3))
            + "{end_if}";
    }

    /** As a format when the decimals are a plain number, like {x|round}, else as round() in maths. */
    private static String convertRound(List<IgiFile.Value> inside) {
        Integer decimals = inside.size() == 2 ? readWholeNumber(inside.get(1)) : null;
        if (decimals == null) {
            return "{" + toMaths("round", inside) + "}";
        }
        String format = decimals > 0 ? "|decimals=" + Math.min(decimals, InfoTextFormat.MAX_DECIMALS) : "|round";
        return "{" + toMaths(inside.get(0)) + format + "}";
    }

    /** Translated once now, into the game's language, when its key and values are plain text. */
    private static String convertTranslation(List<IgiFile.Value> inside) {
        if (inside.isEmpty()) {
            throw new NoInfoText("trans");
        }
        Object[] values = new Object[inside.size()];
        for (int i = 0; i < inside.size(); i++) {
            String text = inside.get(i).text;
            if (text == null || text.contains("{")) {
                throw new NoInfoText("trans");
            }
            values[i] = text.trim();
        }
        String key = (String) values[0];
        return escape(StatCollector.translateToLocalFormatted(key, Arrays.copyOfRange(values, 1, values.length)));
    }

    /** A value as maths or a check, written inside a { }. */
    private static String toMaths(IgiFile.Value value) {
        List<IgiFile.Value> inside = value.values;
        return switch (value.type) {
            case "num", "str" -> toConstant(value.text);
            case "var" -> getTagMaths(value.text.trim());
            case "add" -> join(inside, " + ", 2);
            case "sub" -> join(inside, " - ", 2);
            case "mul" -> join(inside, " * ", 2);
            case "div" -> join(inside, " / ", 2);
            case "mod", "modi" -> join(inside, " % ", 2);
            case "pct" -> join(inside, " / ", 2) + " * 100";
            case "round", "max", "min" -> toMaths(value.type, inside);
            case "and" -> join(inside, " and ", -1);
            case "or" -> join(inside, " or ", -1);
            case "xor" -> join(inside, " != ", 2);
            case "not" -> "not " + toOperand(only(inside, "not"));
            case "equal" -> compareAll(inside, " == ", " and ", true);
            case "contains" -> compareAll(inside, " == ", " or ", true);
            case "greater" -> compareAll(inside, " > ", " and ", false);
            case "less" -> compareAll(inside, " < ", " and ", false);
            default -> throw new NoInfoText(value.type);
        };
    }

    /** round(), max() or min() in maths. Its round takes the decimals second. */
    private static String toMaths(String function, List<IgiFile.Value> inside) {
        if (inside.size() != 2) {
            throw new NoInfoText(function);
        }
        if (function.equals("round")) {
            Integer decimals = readWholeNumber(inside.get(1));
            if (decimals != null && decimals <= 0) {
                return "round(" + toMaths(inside.get(0)) + ")";
            }
        }
        return function + "(" + toMaths(inside.get(0)) + ", " + toMaths(inside.get(1)) + ")";
    }

    /** Each value with the operator between them. A count of -1 takes two or more. */
    private static String join(List<IgiFile.Value> inside, String operator, int count) {
        if (count > 0 ? inside.size() != count : inside.size() < 2) {
            throw new NoInfoText(operator.trim());
        }
        StringBuilder joined = new StringBuilder();
        for (IgiFile.Value value : inside) {
            if (joined.length() > 0) {
                joined.append(operator);
            }
            joined.append(toOperand(value));
        }
        return joined.toString();
    }

    /**
     * Its comparisons with more than two values. Against the first, like a == b and a == c, or each against the next,
     * like a > b and b > c.
     */
    private static String compareAll(List<IgiFile.Value> inside, String operator, String joiner, boolean againstFirst) {
        if (inside.size() < 2) {
            throw new NoInfoText(operator.trim());
        }
        StringBuilder compared = new StringBuilder();
        for (int i = 1; i < inside.size(); i++) {
            if (i > 1) {
                compared.append(joiner);
            }
            compared.append(toOperand(inside.get(againstFirst ? 0 : i - 1)))
                .append(operator)
                .append(toOperand(inside.get(i)));
        }
        return inside.size() > 2 && joiner.equals(" or ") ? "(" + compared + ")" : compared.toString();
    }

    private static IgiFile.Value only(List<IgiFile.Value> inside, String type) {
        if (inside.size() != 1) {
            throw new NoInfoText(type);
        }
        return inside.get(0);
    }

    /** In brackets when it is more than one value, so it stays together inside other maths. */
    private static String toOperand(IgiFile.Value value) {
        String maths = toMaths(value);
        boolean single = switch (value.type) {
            case "num", "str", "round", "max", "min" -> true;
            case "var" -> !maths.contains(" ");
            default -> false;
        };
        return single ? maths : "(" + maths + ")";
    }

    /** A number, true or false, a lone {tag}, or else "text". */
    private static String toConstant(String text) {
        String trimmed = text.trim();
        if (WHOLE_OR_DECIMAL.matcher(trimmed)
            .matches() || trimmed.equals("true")
            || trimmed.equals("false")) {
            return trimmed;
        }
        if (trimmed.startsWith("{") && trimmed.indexOf('}') == trimmed.length() - 1) {
            return getTagMaths(trimmed.substring(1, trimmed.length() - 1));
        }
        if (text.contains("\"") || text.contains("{") || text.contains("$")) {
            throw new NoInfoText("str");
        }
        return "\"" + text + "\"";
    }

    /** Null unless a plain whole number. */
    private static Integer readWholeNumber(IgiFile.Value value) {
        String text = value.text != null ? value.text.trim() : "";
        return text.matches("-?\\d{1,9}") ? Integer.parseInt(text) : null;
    }

    /**
     * A tag as it shows in a line. Effects get their level after the name like it does, as in Speed II.
     */
    private static String getTagText(String name) {
        String ours = findTag(name);
        if (ours.startsWith("effect_") && ours.endsWith("_name")) {
            String level = ours.substring(0, ours.length() - "name".length()) + "level";
            return "{" + ours + "}{if " + level + " > 1} {" + level + "|roman}{end_if}";
        }
        // Wider than ours and leaves a gap, so files write text right after it.
        if (ours.equals("icon:ping")) {
            return "{icon:ping} ";
        }
        // Always two digits there, like 06
        if (ours.equals("hour") || ours.equals("minute")) {
            return "{if " + ours + " < 10}0{end_if}{" + ours + "}";
        }
        return "{" + ours + "}";
    }

    /** A tag inside maths, without its format. Icons have no value to work with. */
    private static String getTagMaths(String name) {
        String ours = findTag(name);
        if (ours.startsWith("icon:")) {
            throw new NoInfoText("icon");
        }
        int format = ours.indexOf('|');
        return format < 0 ? ours : ours.substring(0, format);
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
                converted.append(getTagText(plain.substring(index + 1, close)));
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
     * An item by its id and its meta when given, or a whole picture from a .png file. Its 5 value form draws a whole
     * picture at its own place and size, which becomes the picture at the usual icon size. The forms that cut out part
     * of a picture have no Info Text icon. Items and pictures of mods that are not installed are left out, like it
     * draws nothing for an unknown item.
     */
    private static String convertIcon(List<IgiFile.Value> values) {
        int size = values.size();
        if ((size != 1 && size != 2 && size != 5) || values.get(0).text == null) {
            return "{" + UNSUPPORTED + "icon}";
        }
        String name = values.get(0).text.trim();
        if (size == 5 || name.endsWith(".png")) {
            name = "texture:" + name;
        } else if (size == 2) {
            if (values.get(1).text == null) {
                return "{" + UNSUPPORTED + "icon}";
            }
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

    /** Thrown where a value has no Info Text version, so its whole part is marked instead. */
    private static final class NoInfoText extends RuntimeException {

        private final String type;

        private NoInfoText(String type) {
            super(type, null, false, false);
            this.type = type;
        }
    }
}
