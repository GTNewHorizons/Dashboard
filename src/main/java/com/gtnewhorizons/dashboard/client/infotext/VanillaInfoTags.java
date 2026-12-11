package com.gtnewhorizons.dashboard.client.infotext;

import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.util.MathHelper;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Minecraft's own values, as minecraft: tags. */
@SideOnly(Side.CLIENT)
final class VanillaInfoTags {

    private static final int TICKS_PER_DAY = 24000;
    private static final int DAYS_PER_YEAR = 365;

    private VanillaInfoTags() {}

    static void register() {
        player("x", "position", 1, player -> MathHelper.floor_double(player.posX));
        player("y", "position", 1, player -> MathHelper.floor_double(player.boundingBox.minY));
        player("z", "position", 1, player -> MathHelper.floor_double(player.posZ));
        player("chunk_x", "position", 1, player -> MathHelper.floor_double(player.posX) >> 4);
        player("chunk_z", "position", 1, player -> MathHelper.floor_double(player.posZ) >> 4);

        player(
            "biome",
            "world",
            10,
            player -> player.worldObj.getBiomeGenForCoords(
                MathHelper.floor_double(player.posX),
                MathHelper.floor_double(player.posZ)).biomeName);
        player("dimension", "world", 20, player -> player.worldObj.provider.getDimensionName());

        player("day", "time", 20, player -> player.worldObj.getWorldTime() / TICKS_PER_DAY);
        player("year", "time", 20, player -> player.worldObj.getWorldTime() / TICKS_PER_DAY / DAYS_PER_YEAR + 1);
        player("time_24", "time", 10, player -> getTimeOfDay(player.worldObj.getWorldTime(), false));
        player("time_12", "time", 10, player -> getTimeOfDay(player.worldObj.getWorldTime(), true));

        InfoTags.register("minecraft:fps", "player", 20, VanillaInfoTags::getFps);
        InfoTags.register(
            "minecraft:username",
            "player",
            200,
            () -> Minecraft.getMinecraft()
                .getSession()
                .getUsername());
    }

    /** Only known in a world, so null outside one. */
    private static void player(String name, String group, int refreshTicks,
        Function<EntityClientPlayerMP, Object> value) {
        InfoTags.register("minecraft:" + name, group, refreshTicks, () -> {
            EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
            return player != null ? value.apply(player) : null;
        });
    }

    private static String getTimeOfDay(long worldTime, boolean twelveHours) {
        int ticks = (int) (worldTime % TICKS_PER_DAY);
        int hours = (ticks / 1000 + 6) % 24;
        int minutes = ticks % 1000 * 60 / 1000;
        if (!twelveHours) {
            return String.format("%02d:%02d", hours, minutes);
        }
        int shownHours = hours % 12 == 0 ? 12 : hours % 12;
        return String.format("%02d:%02d %s", shownHours, minutes, hours < 12 ? "AM" : "PM");
    }

    /** Minecraft keeps the number private, but also writes it at the start of its debug text, like "60 fps, ...". */
    private static Object getFps() {
        String debug = Minecraft.getMinecraft().debug;
        int end = debug != null ? debug.indexOf(' ') : -1;
        return end > 0 ? Integer.parseInt(debug.substring(0, end)) : null;
    }
}
