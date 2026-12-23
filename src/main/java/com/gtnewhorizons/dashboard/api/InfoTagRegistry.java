package com.gtnewhorizons.dashboard.api;

import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;

import com.gtnewhorizons.dashboard.client.infotext.InfoTags;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Register a tag players can show in their Info Text, like {mymod:mana}. A value can be a number, true or false, or
 * text. Null means it is not known right now and shows as {?}, and so does a value that throws.
 */
@SideOnly(Side.CLIENT)
public final class InfoTagRegistry {

    private InfoTagRegistry() {}

    /**
     * Register during {@code preInit} or {@code init}. The id is modid:name, and players can also write the name alone
     * while no other tag has it. The group is the heading it is listed under in the Tags box, null to leave it out. The
     * value is read again every refreshTicks game ticks, and only while a shown line uses it.
     */
    public static void register(String id, String group, int refreshTicks, Supplier<Object> value) {
        InfoTags.register(id, group, refreshTicks, value);
    }

    /** Like {@link #register}, for values about the player: only read in a world, null outside one. */
    public static void registerPlayer(String id, String group, int refreshTicks,
        Function<EntityClientPlayerMP, Object> value) {
        register(id, group, refreshTicks, () -> {
            EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
            return player != null ? value.apply(player) : null;
        });
    }

    /** For code that only registers a tag when nobody else did. */
    public static boolean isRegistered(String id) {
        return InfoTags.isRegistered(id);
    }
}
