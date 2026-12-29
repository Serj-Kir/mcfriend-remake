/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public record TraceMode(boolean on) implements FabricPacket
{
    public static final PacketType<TraceMode> TYPE = PacketType.create(McFriend.id("trace_mode"), TraceMode::read);

    public PacketType<?> getType() {
        return TYPE;
    }

    public void write(PacketByteBuf buf) {
        buf.writeBoolean(this.on);
    }

    private static TraceMode read(PacketByteBuf buf) {
        return new TraceMode(buf.readBoolean());
    }
}

