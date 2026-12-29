/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public record BoryaBeds(long[] heads) implements FabricPacket
{
    public static final PacketType<BoryaBeds> TYPE = PacketType.create(McFriend.id("borya_beds"), BoryaBeds::read);

    public PacketType<?> getType() {
        return TYPE;
    }

    public void write(PacketByteBuf buf) {
        buf.writeLongArray(this.heads);
    }

    private static BoryaBeds read(PacketByteBuf buf) {
        return new BoryaBeds(buf.readLongArray());
    }
}

