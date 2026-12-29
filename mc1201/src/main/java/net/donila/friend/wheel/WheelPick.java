/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.wheel;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public record WheelPick(String id, long кровать) implements FabricPacket
{
    public static final PacketType<WheelPick> TYPE = PacketType.create(McFriend.id("wheel_pick"), WheelPick::read);

    public PacketType<?> getType() {
        return TYPE;
    }

    public void write(PacketByteBuf buf) {
        buf.writeString(this.id);
        buf.writeLong(this.кровать);
    }

    private static WheelPick read(PacketByteBuf buf) {
        return new WheelPick(buf.readString(), buf.readLong());
    }
}

