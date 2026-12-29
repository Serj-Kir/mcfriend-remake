/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.PacketByteBuf;

public record ОкноБориМир(int боря, List<Кусок> куски, long[] убрать) implements FabricPacket
{
    public static final PacketType<ОкноБориМир> TYPE = PacketType.create(McFriend.id("borya_window_world"), buf -> ОкноБориМир.прочитать(buf));

    @Override
    public void write(PacketByteBuf buf) {
        записать(buf, this);
    }

    private static void записать(PacketByteBuf buf, ОкноБориМир м) {
        buf.writeVarInt(м.боря);
        buf.writeVarInt(м.куски.size());
        for (Кусок к : м.куски) {
            buf.writeLong(к.где);
            buf.writeByteArray(к.блоки);
            buf.writeByteArray(к.небо);
            buf.writeByteArray(к.свет);
        }
        buf.writeVarInt(м.убрать.length);
        for (Object где : м.убрать) {
            buf.writeLong((long)где);
        }
    }

    private static ОкноБориМир прочитать(PacketByteBuf buf) {
        int боря = buf.readVarInt();
        int сколько = buf.readVarInt();
        ArrayList<Кусок> куски = new ArrayList<Кусок>(сколько);
        for (int i = 0; i < сколько; ++i) {
            куски.add(new Кусок(buf.readLong(), buf.readByteArray(), buf.readByteArray(), buf.readByteArray()));
        }
        long[] убрать = new long[buf.readVarInt()];
        for (int i = 0; i < убрать.length; ++i) {
            убрать[i] = buf.readLong();
        }
        return new ОкноБориМир(боря, куски, убрать);
    }

    public PacketType<?> getType() {
        return TYPE;
    }

    public record Кусок(long где, byte[] блоки, byte[] небо, byte[] свет) {
    }
}

