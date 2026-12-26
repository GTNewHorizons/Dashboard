package com.gtnewhorizons.dashboard.client.infotext;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.function.Function;

import net.minecraft.util.ChatAllowedCharacters;

import org.apache.commons.lang3.StringUtils;

import com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil;
import com.gtnewhorizon.gtnhlib.util.numberformatting.RomanNumerals;
import com.gtnewhorizon.gtnhlib.util.numberformatting.options.CompactOptions;
import com.gtnewhorizon.gtnhlib.util.numberformatting.options.FormatOptions;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * How a part's value is written, from the formats after its |, like {x|decimals=1} or {x|short|percent}.
 */
@SideOnly(Side.CLIENT)
final class InfoTextFormat {

    static final InfoTextFormat PLAIN = new InfoTextFormat(
        2,
        false,
        RoundingMode.HALF_UP,
        false,
        false,
        false,
        false,
        false,
        Function.identity(),
        false,
        null,
        null);
    static final int MAX_DECIMALS = 10;
    private static final int SECONDS_PER_MINUTE = 60;
    private static final int SECONDS_PER_HOUR = 3600;

    private final int decimals;
    private final boolean keepZeros;
    private final RoundingMode rounding;
    private final boolean percent;
    private final boolean time;
    private final boolean roman;
    private final Function<String, String> textCase;
    private final boolean copyable;
    private final String command;
    private final FormatOptions separatorOptions;
    private final CompactOptions shortOptions;
    private final InfoTextMistake mistake;

    private InfoTextFormat(int decimals, boolean keepZeros, RoundingMode rounding, boolean separators, boolean isShort,
        boolean percent, boolean time, boolean roman, Function<String, String> textCase, boolean copyable,
        String command, InfoTextMistake mistake) {
        this.decimals = decimals;
        this.keepZeros = keepZeros;
        this.rounding = rounding;
        this.percent = percent;
        this.time = time;
        this.roman = roman;
        this.textCase = textCase;
        this.copyable = copyable;
        this.command = command;
        this.mistake = mistake;
        separatorOptions = separators ? new FormatOptions().setDecimalPlaces(decimals)
            .setRoundingMode(rounding) : null;
        shortOptions = isShort ? new CompactOptions().setDecimalPlaces(decimals)
            .setRoundingMode(rounding) : null;
    }

    private static InfoTextFormat broken(InfoTextMistake mistake) {
        return new InfoTextFormat(
            0,
            false,
            RoundingMode.HALF_UP,
            false,
            false,
            false,
            false,
            false,
            Function.identity(),
            false,
            null,
            mistake);
    }

    /** The | in the part, leaving out any inside "text". -1 when it has no formats. */
    static int findStart(String part) {
        boolean inText = false;
        for (int i = 0; i < part.length(); i++) {
            char character = part.charAt(i);
            if (character == '"') {
                inText = !inText;
            } else if (character == '|' && !inText) {
                return i;
            }
        }
        return -1;
    }

    /** The formats after the |, each split by another |. */
    static InfoTextFormat read(String formats) {
        Integer typedDecimals = null;
        int defaultDecimals = 2;
        RoundingMode rounding = RoundingMode.HALF_UP;
        boolean separators = false;
        boolean isShort = false;
        boolean percent = false;
        boolean time = false;
        boolean roman = false;
        Function<String, String> textCase = Function.identity();
        boolean copyable = false;
        String command = null;
        for (String typed : formats.split("\\|", -1)) {
            String name = typed.replace(" ", "");
            if (name.startsWith("run=")) {
                if (command != null) {
                    return broken(new InfoTextMistake("two_commands"));
                }
                command = typed.substring(typed.indexOf('=') + 1)
                    .trim();
                String mistake = findCommandMistake(command);
                if (mistake != null) {
                    return broken(new InfoTextMistake(mistake));
                }
                continue;
            }
            if (name.startsWith("decimals=")) {
                typedDecimals = readDecimals(name.substring("decimals=".length()));
                if (typedDecimals == null) {
                    return broken(new InfoTextMistake("bad_decimals", String.valueOf(MAX_DECIMALS)));
                }
                continue;
            }
            switch (name) {
                case "round" -> defaultDecimals = 0;
                case "floor" -> {
                    defaultDecimals = 0;
                    rounding = RoundingMode.FLOOR;
                }
                case "separators" -> separators = true;
                case "short" -> isShort = true;
                case "percent" -> percent = true;
                case "time" -> time = true;
                case "roman" -> roman = true;
                case "lowercase" -> textCase = textCase.andThen(text -> text.toLowerCase(Locale.ROOT));
                case "uppercase" -> textCase = textCase.andThen(text -> text.toUpperCase(Locale.ROOT));
                case "capitalize" -> textCase = textCase.andThen(StringUtils::capitalize);
                case "copy" -> copyable = true;
                case "" -> {
                    return broken(new InfoTextMistake("empty_format"));
                }
                default -> {
                    return broken(new InfoTextMistake("unknown_format", name));
                }
            }
        }
        if (copyable && command != null) {
            return broken(new InfoTextMistake("copy_and_run"));
        }
        boolean typed = typedDecimals != null;
        int decimals = typed ? typedDecimals : defaultDecimals;
        return new InfoTextFormat(
            decimals,
            typed,
            rounding,
            separators,
            isShort,
            percent,
            time,
            roman,
            textCase,
            copyable,
            command,
            null);
    }

    /**
     * Without a / at the start it would be a chat message, and servers kick players who send characters chat does not
     * let you type. Null when the command is fine.
     */
    private static String findCommandMistake(String command) {
        if (!command.startsWith("/") || command.length() == 1) {
            return "bad_command";
        }
        return ChatAllowedCharacters.filerAllowedCharacters(command)
            .equals(command) ? null : "command_character";
    }

    /** Null unless a whole number from 0 to the most decimals. */
    private static Integer readDecimals(String text) {
        try {
            int decimals = Integer.parseInt(text);
            return decimals >= 0 && decimals <= MAX_DECIMALS ? decimals : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    boolean isBroken() {
        return mistake != null;
    }

    /** Null when written right. */
    InfoTextMistake getMistake() {
        return mistake;
    }

    /** Whether its value can be copied by clicking it in chat. */
    boolean isCopyable() {
        return copyable;
    }

    /** The command a click in chat runs, or null. */
    String getCommand() {
        return command;
    }

    /** Null while there is no value, or the number can not be written, like after dividing by zero. */
    String apply(Object value) {
        String text = write(value);
        return text != null ? textCase.apply(text) : null;
    }

    private String write(Object value) {
        if (!(value instanceof Number)) {
            return value != null ? value.toString() : null;
        }
        double number = ((Number) value).doubleValue();
        if (percent && !time) {
            number *= 100;
        }
        if (Double.isNaN(number) || Double.isInfinite(number)) {
            return null;
        }
        if (time) {
            return getTime((long) number);
        }
        long whole = Math.round(number);
        if (roman && whole > 0) {
            return RomanNumerals.toRomanLimited((int) Math.min(whole, Integer.MAX_VALUE), RomanNumerals.MAX);
        }
        String text;
        if (shortOptions != null) {
            text = NumberFormatUtil.formatNumberCompact(number, shortOptions);
        } else if (separatorOptions != null) {
            text = NumberFormatUtil.formatNumber(number, separatorOptions);
        } else {
            BigDecimal rounded = BigDecimal.valueOf(number)
                .setScale(decimals, rounding);
            text = (keepZeros ? rounded : rounded.stripTrailingZeros()).toPlainString();
        }
        return percent ? text + "%" : text;
    }

    /** Seconds as 1:30, or 1:02:05 from an hour on. Parts of a second are left out. */
    private static String getTime(long seconds) {
        String sign = seconds < 0 ? "-" : "";
        long left = Math.abs(seconds);
        long hours = left / SECONDS_PER_HOUR;
        long minutes = left % SECONDS_PER_HOUR / SECONDS_PER_MINUTE;
        long rest = left % SECONDS_PER_MINUTE;
        return hours > 0 ? String.format("%s%d:%02d:%02d", sign, hours, minutes, rest)
            : String.format("%s%d:%02d", sign, minutes, rest);
    }
}
