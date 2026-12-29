/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.PacketByteBuf;

public record ОкноБориОткрыть() implements FabricPacket
{
    public static final PacketType<ОкноБориОткрыть> TYPE = PacketType.create(McFriend.id("borya_window_open"), buf -> new ОкноБориОткрыть());

    @Override
    public void write(PacketByteBuf buf) {
    }

    public PacketType<?> getType() {
        return TYPE;
    }
}

