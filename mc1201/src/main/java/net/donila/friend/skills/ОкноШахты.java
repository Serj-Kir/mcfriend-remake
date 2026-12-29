/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.skills;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public record ОкноШахты() implements FabricPacket
{
    public static final PacketType<ОкноШахты> TYPE = PacketType.create(McFriend.id("mine_window_open"), ОкноШахты::read);

    public PacketType<?> getType() {
        return TYPE;
    }

    public void write(PacketByteBuf buf) {
    }

    private static ОкноШахты read(PacketByteBuf buf) {
        return new ОкноШахты();
    }
}

