/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public record МирЗагружен() implements FabricPacket
{
    public static final PacketType<МирЗагружен> TYPE = PacketType.create(McFriend.id("world_loaded"), МирЗагружен::read);

    public PacketType<?> getType() {
        return TYPE;
    }

    public void write(PacketByteBuf buf) {
    }

    private static МирЗагружен read(PacketByteBuf buf) {
        return new МирЗагружен();
    }
}

