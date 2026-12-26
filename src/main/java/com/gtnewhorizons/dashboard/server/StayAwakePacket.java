package com.gtnewhorizons.dashboard.server;

import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.PacketBuffer;

import com.gtnewhorizon.gtnhlib.network.base.IPacket;

/** Whether the player only counts sheep in bed, or wants to fall asleep. */
public class StayAwakePacket implements IPacket {

    private boolean stayAwake;

    public StayAwakePacket() {}

    public StayAwakePacket(boolean stayAwake) {
        this.stayAwake = stayAwake;
    }

    @Override
    public void encode(PacketBuffer buf) {
        buf.writeBoolean(stayAwake);
    }

    @Override
    public void decode(PacketBuffer buf) {
        stayAwake = buf.readBoolean();
    }

    @Override
    public IPacket executeServer(NetHandlerPlayServer handler) {
        StayAwake.set(handler.playerEntity, stayAwake);
        return null;
    }
}
