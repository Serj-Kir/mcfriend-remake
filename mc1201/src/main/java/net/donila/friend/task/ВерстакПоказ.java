/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public record ВерстакПоказ(boolean on, boolean печка) implements FabricPacket
{
    public static final PacketType<ВерстакПоказ> TYPE = PacketType.create(McFriend.id("table_show"), ВерстакПоказ::read);

    public PacketType<?> getType() {
        return TYPE;
    }

    public void write(PacketByteBuf buf) {
        buf.writeBoolean(this.on);
        buf.writeBoolean(this.печка);
    }

    private static ВерстакПоказ read(PacketByteBuf buf) {
        return new ВерстакПоказ(buf.readBoolean(), buf.readBoolean());
    }
}

