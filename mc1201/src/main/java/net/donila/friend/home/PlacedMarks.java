/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public record PlacedMarks(long[] cells) implements FabricPacket
{
    public static final PacketType<PlacedMarks> TYPE = PacketType.create(McFriend.id("placed_marks"), PlacedMarks::read);

    public PacketType<?> getType() {
        return TYPE;
    }

    public void write(PacketByteBuf buf) {
        buf.writeLongArray(this.cells);
    }

    private static PlacedMarks read(PacketByteBuf buf) {
        return new PlacedMarks(buf.readLongArray());
    }
}

