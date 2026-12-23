package com.gtnewhorizons.dashboard.server;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.PacketBuffer;

import com.gtnewhorizon.gtnhlib.network.base.IPacket;
import com.gtnewhorizons.dashboard.client.infotext.ServerInfoTags;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Server tag values that changed, by name. Null when the server can not or may not give one. */
public class ValuesPacket implements IPacket {

    private static final int NONE = 0;
    private static final int NUMBER = 1;
    private static final int TEXT = 2;
    private static final int MAX_TEXT_LENGTH = 256;

    private Map<String, Object> values = new HashMap<>();

    public ValuesPacket() {}

    public ValuesPacket(Map<String, Object> values) {
        this.values = values;
    }

    @Override
    public void encode(PacketBuffer buf) throws IOException {
        buf.writeVarIntToBuffer(values.size());
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            buf.writeStringToBuffer(entry.getKey());
            Object value = entry.getValue();
            if (value instanceof Number) {
                buf.writeByte(NUMBER);
                buf.writeDouble(((Number) value).doubleValue());
            } else if (value != null) {
                buf.writeByte(TEXT);
                buf.writeStringToBuffer(value.toString());
            } else {
                buf.writeByte(NONE);
            }
        }
    }

    @Override
    public void decode(PacketBuffer buf) throws IOException {
        int count = buf.readVarIntFromBuffer();
        values = new HashMap<>();
        for (int i = 0; i < count; i++) {
            String name = buf.readStringFromBuffer(MAX_TEXT_LENGTH);
            values.put(name, switch (buf.readByte()) {
                case NUMBER -> buf.readDouble();
                case TEXT -> buf.readStringFromBuffer(MAX_TEXT_LENGTH);
                default -> null;
            });
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IPacket executeClient(NetHandlerPlayClient handler) {
        ServerInfoTags.receive(values);
        return null;
    }
}
