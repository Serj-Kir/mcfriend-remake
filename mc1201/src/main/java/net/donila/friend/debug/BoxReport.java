/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public record BoxReport(boolean hasA, BlockPos a, boolean hasB, BlockPos b) implements FabricPacket
{
    public static final PacketType<BoxReport> TYPE = PacketType.create(McFriend.id("box"), BoxReport::read);

    public static BoxReport none() {
        return new BoxReport(false, BlockPos.ORIGIN, false, BlockPos.ORIGIN);
    }

    public PacketType<?> getType() {
        return TYPE;
    }

    public void write(PacketByteBuf buf) {
        buf.writeBoolean(this.hasA);
        buf.writeBlockPos(this.a);
        buf.writeBoolean(this.hasB);
        buf.writeBlockPos(this.b);
    }

    private static BoxReport read(PacketByteBuf buf) {
        return new BoxReport(buf.readBoolean(), buf.readBlockPos(), buf.readBoolean(), buf.readBlockPos());
    }
}

