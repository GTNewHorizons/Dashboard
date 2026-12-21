package com.gtnewhorizons.dashboard.client.infotext;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.gtnewhorizons.dashboard.server.DashboardNetwork;
import com.gtnewhorizons.dashboard.server.ServerTag;
import com.gtnewhorizons.dashboard.server.SubscribePacket;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Tags the server works out, like {tps}. {?} until a server with Dashboard sends them, which it only does for the ones
 * shown blocks of the active layout use.
 */
@SideOnly(Side.CLIENT)
@EventBusSubscriber(side = Side.CLIENT)
public final class ServerInfoTags {

    private static final String PREFIX = "minecraft:";
    private static final int TICKS_PER_SECOND = 20;
    private static final Map<ServerTag, Pattern> USES = new EnumMap<>(ServerTag.class);
    private static final Map<String, Object> VALUES = new HashMap<>();

    private static Set<String> needed = Collections.emptySet();
    private static Set<String> sent = Collections.emptySet();
    private static boolean serverHasDashboard;

    private ServerInfoTags() {}

    static void register() {
        for (ServerTag tag : ServerTag.values()) {
            String name = tag.getName();
            InfoTags.register(
                PREFIX + name,
                tag.getGroup(),
                tag.isCountdown() ? TICKS_PER_SECOND : 1,
                tag.isCountdown() ? () -> getSecondsLeft(VALUES.get(name)) : () -> VALUES.get(name));
            // {slime_chunk} works it out from the seed
            String names = tag == ServerTag.SEED ? "(" + name + "|slime_chunk)" : name;
            // The name alone or with its prefix, but not inside a longer name like my_tps
            USES.put(tag, Pattern.compile("(?<![\\w:])(" + PREFIX + ")?" + names + "(?![\\w:])"));
        }
    }

    /** The seed the server sent, null when it did not. */
    static Long getSeed() {
        Object seed = VALUES.get(ServerTag.SEED.getName());
        try {
            return seed != null ? Long.parseLong(seed.toString()) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** From the world tick it ends at, rounded up so it shows 0 only once it ended. */
    private static Object getSecondsLeft(Object endTick) {
        WorldClient world = Minecraft.getMinecraft().theWorld;
        if (!(endTick instanceof Number) || world == null) {
            return null;
        }
        double ticksLeft = ((Number) endTick).doubleValue() - world.getTotalWorldTime();
        return (long) Math.max(0, Math.ceil(ticksLeft / TICKS_PER_SECOND));
    }

    /** The lines of the shown blocks changed, so the server may need to send other tags. */
    static void updateNeeded(Collection<String> lines) {
        Set<String> names = new HashSet<>();
        for (Map.Entry<ServerTag, Pattern> entry : USES.entrySet()) {
            for (String line : lines) {
                if (entry.getValue()
                    .matcher(line)
                    .find()) {
                    names.add(
                        entry.getKey()
                            .getName());
                    break;
                }
            }
        }
        needed = names;
        sendNeeded();
    }

    public static void onHandshake() {
        serverHasDashboard = true;
        sent = Collections.emptySet();
        sendNeeded();
    }

    public static void receive(Map<String, Object> values) {
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            if (entry.getValue() != null) {
                VALUES.put(entry.getKey(), entry.getValue());
            } else {
                VALUES.remove(entry.getKey());
            }
        }
    }

    /** Only when it changed since the last time, so typing in the editor does not send anything. */
    private static void sendNeeded() {
        if (serverHasDashboard && !needed.equals(sent)) {
            sent = needed;
            DashboardNetwork.getChannel()
                .sendToServer(new SubscribePacket(needed));
        }
    }

    /**
     * The next server starts without values, until it says it has Dashboard. On leaving, since joining can be reported
     * after the server's handshake already came. Comes from the network thread, so done on the game's.
     */
    @SubscribeEvent
    public static void onDisconnected(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        Minecraft.getMinecraft()
            .func_152344_a(() -> {
                serverHasDashboard = false;
                sent = Collections.emptySet();
                VALUES.clear();
            });
    }
}
