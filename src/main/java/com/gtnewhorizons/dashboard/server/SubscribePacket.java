package com.gtnewhorizons.dashboard.server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.PacketBuffer;

import com.gtnewhorizon.gtnhlib.network.base.IPacket;

/** The server tags the player's Info Text shows, sent again whenever they change. Empty stops them. */
public class SubscribePacket implements IPacket {

    private static final int MAX_NAMES = 64;
    private static final int MAX_NAME_LENGTH = 64;

    private List<String> names = new ArrayList<>();

    public SubscribePacket() {}

    public SubscribePacket(Collection<String> names) {
        this.names = new ArrayList<>(names);
    }

    @Override
    public void encode(PacketBuffer buf) throws IOException {
        buf.writeVarIntToBuffer(names.size());
        for (String name : names) {
            buf.writeStringToBuffer(name);
        }
    }

    @Override
    public void decode(PacketBuffer buf) throws IOException {
        int count = buf.readVarIntFromBuffer();
        if (count < 0 || count > MAX_NAMES) {
            throw new IOException("Too many server tags: " + count);
        }
        names = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            names.add(buf.readStringFromBuffer(MAX_NAME_LENGTH));
        }
    }

    @Override
    public IPacket executeServer(NetHandlerPlayServer handler) {
        ServerTagSender.subscribe(handler.playerEntity, names);
        return null;
    }
}
