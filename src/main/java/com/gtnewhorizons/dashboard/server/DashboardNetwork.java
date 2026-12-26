package com.gtnewhorizons.dashboard.server;

import com.gtnewhorizon.gtnhlib.network.base.NetworkChannel;
import com.gtnewhorizons.dashboard.Dashboard;

/** Between a client and a server that both have Dashboard. */
public final class DashboardNetwork {

    private static NetworkChannel channel;

    private DashboardNetwork() {}

    public static void register() {
        channel = new NetworkChannel(Dashboard.MODID);
        channel.toClient(new HandshakePacket());
        channel.toServer(new SubscribePacket());
        channel.toClient(new ValuesPacket());
        channel.toServer(new StayAwakePacket());
    }

    public static NetworkChannel getChannel() {
        return channel;
    }
}
