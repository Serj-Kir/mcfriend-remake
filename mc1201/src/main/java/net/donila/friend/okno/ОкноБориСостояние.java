/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Meter;
import net.donila.friend.okno.ДелоСтрокой;
import net.minecraft.item.ItemStack;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.PacketByteBuf;

public record ОкноБориСостояние(int боря, int x, int y, int z, float здоровье, float здоровьеИз, float сытость, float сытостьИз, float силы, float силыИз, String дело, ItemStack значок, int значокОсобый, ItemStack вРуке, ItemStack вЛевой, float солнце, float дождь, float гроза, float блоки, int вещи) implements FabricPacket
{
    public static final PacketType<ОкноБориСостояние> TYPE = PacketType.create(McFriend.id("borya_window_state"), buf -> ОкноБориСостояние.прочитать(buf));

    public static ОкноБориСостояние из(BoryaEntity б) {
        Meter сыт = б.meters().get("сытость");
        Meter сил = б.meters().get("энергия");
        ДелоСтрокой.Дело дело = ДелоСтрокой.из(б);
        return new ОкноБориСостояние(б.getId(), б.getBlockX(), б.getBlockY(), б.getBlockZ(), б.getHealth(), б.getMaxHealth(), сыт == null ? 0.0f : (float)сыт.value(), сыт == null ? 0.0f : (float)сыт.max(), сил == null ? 0.0f : (float)сил.value(), сил == null ? 0.0f : (float)сил.max(), дело.строка(), дело.значок(), дело.особый(), б.getMainHandStack().copy(), б.getOffHandStack().copy(), б.getWorld().getDimension().getSkyAngle(б.getWorld().getTimeOfDay()), б.getWorld().getRainGradient(1.0f), б.getWorld().getThunderGradient(1.0f), б.запасБлоков().доляВОкне(б), б.запасДерева().вещиВОкне() | б.запасЖелеза().вОкне());
    }

    @Override
    public void write(PacketByteBuf buf) {
        записать(buf, this);
    }

    private static void записать(PacketByteBuf buf, ОкноБориСостояние с) {
        buf.writeVarInt(с.боря);
        buf.writeVarInt(с.x);
        buf.writeVarInt(с.y);
        buf.writeVarInt(с.z);
        buf.writeFloat(с.здоровье);
        buf.writeFloat(с.здоровьеИз);
        buf.writeFloat(с.сытость);
        buf.writeFloat(с.сытостьИз);
        buf.writeFloat(с.силы);
        buf.writeFloat(с.силыИз);
        buf.writeString(с.дело);
        buf.writeItemStack(с.значок);
        buf.writeByte(с.значокОсобый);
        buf.writeItemStack(с.вРуке);
        buf.writeItemStack(с.вЛевой);
        buf.writeFloat(с.солнце);
        buf.writeFloat(с.дождь);
        buf.writeFloat(с.гроза);
        buf.writeFloat(с.блоки);
        buf.writeVarInt(с.вещи);
    }

    private static ОкноБориСостояние прочитать(PacketByteBuf buf) {
        return new ОкноБориСостояние(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readString(), buf.readItemStack(), buf.readByte(), buf.readItemStack(), buf.readItemStack(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readVarInt());
    }

    public PacketType<?> getType() {
        return TYPE;
    }
}

