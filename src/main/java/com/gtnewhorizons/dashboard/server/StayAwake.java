package com.gtnewhorizons.dashboard.server;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;

/** Players who lie in bed counting sheep. The night is not skipped while there are any. */
@EventBusSubscriber
public final class StayAwake {

    /** Time for a player's game to ask, since sleep percentage mods can skip the night right after lying down. */
    private static final int TICKS_TO_ASK = 20;
    /** A bit longer than counting all the sheep takes, so nobody can hold back the night for longer. */
    private static final long MAX_MILLIS = 4 * 60 * 1000;
    private static final Map<UUID, Long> AWAKE_UNTIL = new HashMap<>();

    private StayAwake() {}

    static void set(EntityPlayerMP player, boolean stayAwake) {
        if (!stayAwake) {
            AWAKE_UNTIL.replace(player.getUniqueID(), 0L);
        } else if (player.isPlayerSleeping()) {
            AWAKE_UNTIL.putIfAbsent(player.getUniqueID(), System.currentTimeMillis() + MAX_MILLIS);
        }
    }

    /** Only with someone in bed, since sleep percentage mods can still want to skip it after everyone got up. */
    public static boolean canSkipNight(World world) {
        boolean anyoneInBed = false;
        for (EntityPlayer player : world.playerEntities) {
            if (!player.isPlayerSleeping()) {
                continue;
            }
            if (player.getSleepTimer() < TICKS_TO_ASK
                || System.currentTimeMillis() < AWAKE_UNTIL.getOrDefault(player.getUniqueID(), 0L)) {
                return false;
            }
            anyoneInBed = true;
        }
        return anyoneInBed;
    }

    @SubscribeEvent
    public static void onWakeUp(PlayerWakeUpEvent event) {
        // In singleplayer the client's copy of the player wakes up too, on another thread
        if (event.entityPlayer instanceof EntityPlayerMP player) {
            AWAKE_UNTIL.remove(player.getUniqueID());
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        AWAKE_UNTIL.remove(event.player.getUniqueID());
    }
}
