package com.gtnewhorizons.dashboard.server;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.gtnewhorizons.dashboard.DashboardServerConfig;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Sends each player the server tags their Info Text shows, on its own timer instead of answering every ask, and only
 * the values that changed. Players are forgotten when they leave.
 */
@EventBusSubscriber
public final class ServerTagSender {

    private static final int SEND_EVERY_TICKS = 20;
    private static final int OP_LEVEL = 2;

    private static final Map<UUID, Subscription> SUBSCRIPTIONS = new HashMap<>();
    private static int ticks;

    private ServerTagSender() {}

    static void subscribe(EntityPlayerMP player, List<String> names) {
        if (!DashboardServerConfig.serverTags) {
            return;
        }
        Set<ServerTag> tags = EnumSet.noneOf(ServerTag.class);
        for (String name : names) {
            ServerTag tag = ServerTag.find(name);
            if (tag != null) {
                tags.add(tag);
            }
        }
        if (tags.isEmpty()) {
            SUBSCRIPTIONS.remove(player.getUniqueID());
            return;
        }
        Subscription subscription = SUBSCRIPTIONS.computeIfAbsent(player.getUniqueID(), id -> new Subscription());
        subscription.tags = tags;
        subscription.sent.keySet()
            .retainAll(tags);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (DashboardServerConfig.serverTags && event.player instanceof EntityPlayerMP player) {
            DashboardNetwork.getChannel()
                .sendTo(new HandshakePacket(), player);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        SUBSCRIPTIONS.remove(event.player.getUniqueID());
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SUBSCRIPTIONS.isEmpty() || ++ticks % SEND_EVERY_TICKS != 0) {
            return;
        }
        for (Object object : MinecraftServer.getServer()
            .getConfigurationManager().playerEntityList) {
            EntityPlayerMP player = (EntityPlayerMP) object;
            Subscription subscription = SUBSCRIPTIONS.get(player.getUniqueID());
            if (subscription != null) {
                send(player, subscription);
            }
        }
    }

    private static void send(EntityPlayerMP player, Subscription subscription) {
        Map<String, Object> changed = new HashMap<>();
        for (ServerTag tag : subscription.tags) {
            Object value = isAllowed(player, tag) ? tag.read(player) : null;
            if (!subscription.sent.containsKey(tag) || tag.hasChanged(subscription.sent.get(tag), value)) {
                subscription.sent.put(tag, value);
                changed.put(tag.getName(), value);
            }
        }
        if (!changed.isEmpty()) {
            DashboardNetwork.getChannel()
                .sendTo(new ValuesPacket(changed), player);
        }
    }

    private static boolean isAllowed(EntityPlayerMP player, ServerTag tag) {
        if (!DashboardServerConfig.serverTags) {
            return false;
        }
        return switch (tag.getAccess()) {
            case ANYONE -> true;
            case DEBUG -> DashboardServerConfig.debugTags
                && (!DashboardServerConfig.debugTagsOpsOnly || player.canCommandSenderUseCommand(OP_LEVEL, ""));
            case SEED -> DashboardServerConfig.shareSeed || isWorldOwner(player);
        };
    }

    /** The player whose singleplayer world it is, also once opened to LAN. */
    private static boolean isWorldOwner(EntityPlayerMP player) {
        return !player.mcServer.isDedicatedServer() && player.getCommandSenderName()
            .equals(player.mcServer.getServerOwner());
    }

    private static final class Subscription {

        private Set<ServerTag> tags = EnumSet.noneOf(ServerTag.class);
        /** The last value sent for each tag, to only send changes. */
        private final Map<ServerTag, Object> sent = new EnumMap<>(ServerTag.class);
    }
}
