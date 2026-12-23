package com.gtnewhorizons.dashboard.client.infotext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.ToIntFunction;

import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.StatCollector;

import com.gtnewhorizon.gtnhlib.util.numberformatting.RomanNumerals;
import com.gtnewhorizons.dashboard.client.StatusEffects;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The effects on you, as minecraft: tags. Every effect gets its time and level by name, like {speed_time}, and by id,
 * like {potion_1_time}. Only the examples are listed in the Tags box, since mods add many effects.
 */
@SideOnly(Side.CLIENT)
final class PotionInfoTags {

    private static final String GROUP = "potions";
    private static final int REFRESH_TICKS = 5;
    private static final int TICKS_PER_SECOND = 20;
    /** Minecraft's effects by id, with their names from newer versions, since 1.7.10 only has lang keys. */
    private static final String[] VANILLA_NAMES = { null, "speed", "slowness", "haste", "mining_fatigue", "strength",
        "instant_health", "instant_damage", "jump_boost", "nausea", "regeneration", "resistance", "fire_resistance",
        "water_breathing", "invisibility", "blindness", "night_vision", "hunger", "weakness", "poison", "wither",
        "health_boost", "absorption", "saturation" };
    /** The effect listed as the example in the Tags box. */
    private static final int EXAMPLE_ID = 1;
    /** How many effects get numbered tags, like {effect_1_name}. */
    private static final int NUMBERED = 10;
    private static final Map<String, Potion> BY_NAME = new HashMap<>();

    private PotionInfoTags() {}

    /** By the name its tags use, like speed, or by its id. Null when there is no such effect. */
    static Potion findEffect(String nameOrId) {
        if (!nameOrId.isEmpty() && nameOrId.chars()
            .allMatch(Character::isDigit)) {
            try {
                int id = Integer.parseInt(nameOrId);
                return id < Potion.potionTypes.length ? Potion.potionTypes[id] : null;
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return BY_NAME.get(nameOrId);
    }

    /** After every mod's init, so their effects are in. */
    static void register() {
        VanillaInfoTags.player("potion_count", GROUP, REFRESH_TICKS, player -> getEffects(player).size());
        VanillaInfoTags.player("potions", GROUP, REFRESH_TICKS, player -> getList(player, false));
        VanillaInfoTags.player("potion_ids", GROUP, REFRESH_TICKS, player -> getList(player, true));
        for (int number = 1; number <= NUMBERED; number++) {
            registerNumbered(number);
        }
        for (Potion potion : Potion.potionTypes) {
            if (potion == null) {
                continue;
            }
            String group = potion.id == EXAMPLE_ID ? GROUP : null;
            String name = getName(potion);
            // A name like potion_5 would clash with the id tags
            if (name != null && !name.matches("potion_\\d+") && BY_NAME.putIfAbsent(name, potion) == null) {
                registerEffect(name, potion, group);
            }
            registerEffect("potion_" + potion.id, potion, group);
        }
    }

    private static void registerEffect(String name, Potion potion, String group) {
        VanillaInfoTags.player(
            name + "_time",
            group,
            REFRESH_TICKS,
            player -> getEffect(player, potion, effect -> effect.getDuration() / TICKS_PER_SECOND));
        VanillaInfoTags.player(
            name + "_level",
            group,
            REFRESH_TICKS,
            player -> getEffect(player, potion, effect -> effect.getAmplifier() + 1));
    }

    /** The effect at that place in {@link #getEffects}, counted from 1. Empty or 0 when you have fewer effects. */
    private static void registerNumbered(int number) {
        String prefix = "effect_" + number;
        String group = number == 1 ? GROUP : null;
        VanillaInfoTags.player(prefix + "_name", group, REFRESH_TICKS, player -> {
            PotionEffect effect = getEffectAt(player, number);
            return effect != null ? StatCollector.translateToLocal(effect.getEffectName()) : "";
        });
        VanillaInfoTags.player(prefix + "_level", group, REFRESH_TICKS, player -> {
            PotionEffect effect = getEffectAt(player, number);
            return effect != null ? effect.getAmplifier() + 1 : 0;
        });
        VanillaInfoTags.player(prefix + "_time", group, REFRESH_TICKS, player -> {
            PotionEffect effect = getEffectAt(player, number);
            return effect != null ? effect.getDuration() / TICKS_PER_SECOND : 0;
        });
        VanillaInfoTags.player(prefix + "_bad", group, REFRESH_TICKS, player -> {
            PotionEffect effect = getEffectAt(player, number);
            return effect != null && Potion.potionTypes[effect.getPotionID()].isBadEffect();
        });
    }

    /** 0 while the effect is not on you, so ifs like {if speed_time > 0} work. */
    private static int getEffect(EntityClientPlayerMP player, Potion potion, ToIntFunction<PotionEffect> value) {
        PotionEffect effect = player.getActivePotionEffect(potion);
        return effect != null ? value.applyAsInt(effect) : 0;
    }

    /** The effects on you that Minecraft knows, always in the same order, for the lists, numbers and icons. */
    static List<PotionEffect> getEffects(EntityPlayer player) {
        List<PotionEffect> effects = new ArrayList<>();
        for (Object object : player.getActivePotionEffects()) {
            PotionEffect effect = (PotionEffect) object;
            if (effect.getPotionID() < Potion.potionTypes.length && Potion.potionTypes[effect.getPotionID()] != null) {
                effects.add(effect);
            }
        }
        return effects;
    }

    /** Counted from 1. Null when you have fewer effects. */
    static PotionEffect getEffectAt(EntityPlayer player, int number) {
        List<PotionEffect> effects = getEffects(player);
        return number >= 1 && number <= effects.size() ? effects.get(number - 1) : null;
    }

    /** Like "Speed II 1:30, Haste 0:45", or with ids like "Speed (1), Haste (3)". */
    private static String getList(EntityClientPlayerMP player, boolean ids) {
        List<String> shown = new ArrayList<>();
        for (PotionEffect effect : getEffects(player)) {
            Potion potion = Potion.potionTypes[effect.getPotionID()];
            String name = StatCollector.translateToLocal(potion.getName());
            if (ids) {
                shown.add(name + " (" + potion.id + ")");
                continue;
            }
            int level = effect.getAmplifier() + 1;
            String levelText = level > 1 ? " " + RomanNumerals.toRomanLimited(level, RomanNumerals.MAX) : "";
            shown.add(name + levelText + " " + StatusEffects.getTime(effect));
        }
        return String.join(", ", shown);
    }

    /**
     * Minecraft's own from the list, others from their lang key: potion.warpWard becomes warp_ward. Null when nothing
     * is left of it.
     */
    private static String getName(Potion potion) {
        if (potion.id < VANILLA_NAMES.length && VANILLA_NAMES[potion.id] != null) {
            return VANILLA_NAMES[potion.id];
        }
        String key = potion.getName();
        String name = key.substring(key.lastIndexOf('.') + 1)
            .replaceAll("([a-z0-9])([A-Z])", "$1_$2")
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]+", "_")
            .replaceAll("^_+|_+$", "");
        return name.isEmpty() ? null : name;
    }
}
