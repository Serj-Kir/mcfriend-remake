/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public record ChiselMode(boolean on) implements FabricPacket
{
    public static final PacketType<ChiselMode> TYPE = PacketType.create(McFriend.id("chisel_mode"), ChiselMode::read);

    public PacketType<?> getType() {
        return TYPE;
    }

    public void write(PacketByteBuf buf) {
        buf.writeBoolean(this.on);
    }

    private static ChiselMode read(PacketByteBuf buf) {
        return new ChiselMode(buf.readBoolean());
    }
}

