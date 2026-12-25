package com.gtnewhorizons.dashboard.server;

import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.PacketBuffer;

import com.gtnewhorizon.gtnhlib.network.base.IPacket;
import com.gtnewhorizons.dashboard.client.infotext.ServerInfoTags;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Tells a joining player that the server has Dashboard and sends server tags. */
public class HandshakePacket implements IPacket {

    private boolean canStayAwakeInBed;

    @Override
    public void encode(PacketBuffer buf) {
        buf.writeBoolean(true);
    }

    /** Dashboard 1.0.38 and older sends nothing here and does not know {@link StayAwakePacket}. */
    @Override
    public void decode(PacketBuffer buf) {
        canStayAwakeInBed = buf.isReadable() && buf.readBoolean();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IPacket executeClient(NetHandlerPlayClient handler) {
        ServerInfoTags.onHandshake(canStayAwakeInBed);
        return null;
    }
}
