package com.gtnewhorizons.dashboard.client.infotext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.player.EntityPlayer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Other players near you, closest first, as minecraft: tags like {nearby_player_1_name}. */
@SideOnly(Side.CLIENT)
final class NearbyPlayerInfoTags {

    private static final String GROUP = "nearby_players";
    private static final int REFRESH_TICKS = 10;
    private static final int NUMBERED = 10;

    private static List<EntityPlayer> nearby = new ArrayList<>();
    private static int foundTick;
    private static boolean isFound;

    private NearbyPlayerInfoTags() {}

    static void register() {
        VanillaInfoTags.player("nearby_player_count", GROUP, REFRESH_TICKS, player -> getNearby(player).size());
        for (int number = 1; number <= NUMBERED; number++) {
            int place = number;
            String prefix = "nearby_player_" + number;
            String group = number == 1 ? GROUP : null;
            VanillaInfoTags.player(prefix + "_name", group, REFRESH_TICKS, player -> {
                EntityPlayer other = getNearbyAt(player, place);
                return other != null ? other.getCommandSenderName() : "";
            });
            VanillaInfoTags.player(prefix + "_distance", group, REFRESH_TICKS, player -> {
                EntityPlayer other = getNearbyAt(player, place);
                return other != null ? player.getDistanceToEntity(other) : 0;
            });
        }
    }

    /** Counted from 1. Null when fewer players are near. */
    private static EntityPlayer getNearbyAt(EntityClientPlayerMP player, int number) {
        List<EntityPlayer> players = getNearby(player);
        return number <= players.size() ? players.get(number - 1) : null;
    }

    /**
     * The players your game has loaded, about as far as you can see, closest first. Sneaking players are left out, like
     * their name tags. Found once per tick for all the tags.
     */
    private static List<EntityPlayer> getNearby(EntityClientPlayerMP player) {
        int tick = InfoTags.getTick();
        if (isFound && foundTick == tick) {
            return nearby;
        }
        List<EntityPlayer> found = new ArrayList<>();
        for (Object object : player.worldObj.playerEntities) {
            EntityPlayer other = (EntityPlayer) object;
            if (other != player && !other.isSneaking()) {
                found.add(other);
            }
        }
        found.sort(Comparator.comparingDouble(player::getDistanceSqToEntity));
        nearby = found;
        foundTick = tick;
        isFound = true;
        return nearby;
    }
}
