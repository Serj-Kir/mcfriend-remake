/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.net;

import java.util.Iterator;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.minecraft.world.World;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public record ЗаказДобычиПакет(String блок, int надо, boolean отмена) implements FabricPacket
{
    public static final PacketType<ЗаказДобычиПакет> TYPE = PacketType.create(McFriend.id("mine_order"), ЗаказДобычиПакет::read);

    public PacketType<?> getType() {
        return TYPE;
    }

    public void write(PacketByteBuf buf) {
        buf.writeString(this.блок);
        buf.writeVarInt(this.надо);
        buf.writeBoolean(this.отмена);
    }

    private static ЗаказДобычиПакет read(PacketByteBuf buf) {
        return new ЗаказДобычиПакет(buf.readString(), buf.readVarInt(), buf.readBoolean());
    }

    public static void принять(ЗаказДобычиПакет пакет, ServerPlayerEntity игрок) {
        World object = игрок.getWorld();
        if (!(object instanceof ServerWorld)) {
            return;
        }
        ServerWorld мир = (ServerWorld)object;
        Iterator<? extends BoryaEntity> найденные = мир.getEntitiesByType(ModEntities.BORYA, б -> б.isAlive() && б.хозяин() != null && б.хозяин().equals(игрок.getUuid())).iterator();
        if (найденные.hasNext()) {
            BoryaEntity боря = найденные.next();
            if (пакет.отмена()) {
                боря.заказДобычи().сбросить();
            } else {
                боря.заказДобычи().начать(игрок.getUuid(), пакет.блок(), пакет.надо());
            }
            return;
        }
    }
}

