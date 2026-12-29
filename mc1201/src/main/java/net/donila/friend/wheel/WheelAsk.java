/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.wheel;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public record WheelAsk(long смотрю) implements FabricPacket
{
    public static final long НИКУДА = Long.MIN_VALUE;
    public static final PacketType<WheelAsk> TYPE = PacketType.create(McFriend.id("wheel_ask"), WheelAsk::read);

    public PacketType<?> getType() {
        return TYPE;
    }

    public void write(PacketByteBuf buf) {
        buf.writeLong(this.смотрю);
    }

    private static WheelAsk read(PacketByteBuf buf) {
        return new WheelAsk(buf.readLong());
    }
}

