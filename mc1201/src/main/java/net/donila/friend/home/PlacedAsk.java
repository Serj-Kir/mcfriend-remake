/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public record PlacedAsk(int radius) implements FabricPacket
{
    public static final PacketType<PlacedAsk> TYPE = PacketType.create(McFriend.id("placed_ask"), PlacedAsk::read);

    public PacketType<?> getType() {
        return TYPE;
    }

    public void write(PacketByteBuf buf) {
        buf.writeVarInt(this.radius);
    }

    private static PlacedAsk read(PacketByteBuf buf) {
        return new PlacedAsk(buf.readVarInt());
    }
}

