package com.gtnewhorizons.dashboard.client.infotext;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.MathHelper;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.gtnewhorizons.dashboard.api.InfoTagRegistry;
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
    private static final Pattern PART = Pattern.compile("\\{([^}]*)\\}");
    private static final Pattern QUOTED = Pattern.compile("\"[^\"]*\"");
    private static final Map<String, Object> VALUES = new HashMap<>();

    private static Set<String> needed = Collections.emptySet();
    private static Set<String> sent = Collections.emptySet();
    private static boolean serverHasDashboard;
    private static boolean canStayAwakeInBed;

    private ServerInfoTags() {}

    static void register() {
        for (ServerTag tag : ServerTag.values()) {
            String name = tag.getName();
            InfoTagRegistry.register(
                PREFIX + name,
                tag.getGroup(),
                tag.isCountdown() ? TICKS_PER_SECOND : 1,
                tag.isCountdown() ? () -> getSecondsLeft(VALUES.get(name)) : () -> VALUES.get(name));
            String names = "(" + name + getAlsoUsedBy(tag) + ")";
            // The name alone or with its prefix, but not inside a longer name like my_tps
            USES.put(tag, Pattern.compile("(?<![\\w:])(" + PREFIX + ")?" + names + "(?![\\w:])"));
        }
        InfoTagRegistry.register(PREFIX + "next_rain", "world", TICKS_PER_SECOND, ServerInfoTags::getNextRain);
    }

    /** Client tags worked out from a server tag, so lines using them need it too. */
    private static String getAlsoUsedBy(ServerTag tag) {
        return switch (tag) {
            case SEED -> "|slime_chunk";
            case RAIN_TIME -> "|next_rain";
            default -> "";
        };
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

    /** The rain timer as text, so lines can check it: 45s, 12m or 2h, none where it can not rain, ? while not known. */
    private static String getNextRain() {
        Minecraft minecraft = Minecraft.getMinecraft();
        WorldClient world = minecraft.theWorld;
        if (world == null || minecraft.thePlayer == null) {
            return "?";
        }
        int x = MathHelper.floor_double(minecraft.thePlayer.posX);
        int z = MathHelper.floor_double(minecraft.thePlayer.posZ);
        if (!world.blockExists(x, 64, z)) {
            return "?";
        }
        if (!world.provider.canDoRainSnowIce(world.getChunkFromBlockCoords(x, z))) {
            return "none";
        }
        Object secondsLeft = getSecondsLeft(VALUES.get(ServerTag.RAIN_TIME.getName()));
        if (!(secondsLeft instanceof Long seconds)) {
            return "?";
        }
        if (seconds < 60) {
            return seconds + "s";
        }
        return seconds < 3600 ? seconds / 60 + "m" : seconds / 3600 + "h";
    }

    /** The lines of the shown blocks changed, so the server may need to send other tags. */
    static void updateNeeded(Collection<String> lines) {
        List<String> codes = new ArrayList<>();
        for (String line : lines) {
            codes.add(getCode(line));
        }
        Set<String> names = new HashSet<>();
        for (Map.Entry<ServerTag, Pattern> entry : USES.entrySet()) {
            for (String code : codes) {
                if (entry.getValue()
                    .matcher(code)
                    .find()) {
                    names.add(
                        entry.getKey()
                            .getName());
                    break;
                }
            }
        }
        needed = names;
        VALUES.keySet()
            .retainAll(needed);
        sendNeeded();
    }

    /** Only the code inside { }, so plain words never count as tag names. */
    private static String getCode(String line) {
        StringBuilder code = new StringBuilder();
        Matcher part = PART.matcher(line);
        while (part.find()) {
            code.append(' ')
                .append(
                    QUOTED.matcher(part.group(1))
                        .replaceAll(""));
        }
        return code.toString();
    }

    public static void onHandshake(boolean serverCanStayAwakeInBed) {
        serverHasDashboard = true;
        canStayAwakeInBed = serverCanStayAwakeInBed;
        sent = Collections.emptySet();
        sendNeeded();
    }

    /** Whether the server lets you lie in bed without falling asleep. */
    public static boolean canStayAwakeInBed() {
        return canStayAwakeInBed;
    }

    public static void receive(Map<String, Object> values) {
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            if (!sent.contains(entry.getKey())) {
                continue;
            }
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
                canStayAwakeInBed = false;
                sent = Collections.emptySet();
                VALUES.clear();
            });
    }
}
