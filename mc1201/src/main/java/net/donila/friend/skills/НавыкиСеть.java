/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.skills;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.SkillTiers;
import net.donila.friend.skills.WorldSkills;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public final class НавыкиСеть {
    private static final int КАЖДЫЕ_ТИКОВ = 5;
    private static final Map<UUID, Long> ПОСЛАНО = new HashMap<UUID, Long>();
    private static final String РАЗДЕЛ = "\u0001";

    private НавыкиСеть() {
    }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(Действие.TYPE, (д, player, responseSender) -> player.server.execute(() -> НавыкиСеть.применить(player, д)));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> НавыкиСеть.послать(handler.getPlayer(), true)));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> server.execute(() -> ПОСЛАНО.remove(handler.getPlayer().getUuid())));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ПОСЛАНО.clear());
        ServerTickEvents.END_SERVER_TICK.register(НавыкиСеть::тик);
    }

    private static void тик(MinecraftServer server) {
        if (server.getTicks() % 5 != 0) {
            return;
        }
        for (ServerPlayerEntity игрок : server.getPlayerManager().getPlayerList()) {
            НавыкиСеть.послать(игрок, false);
        }
    }

    private static void послать(ServerPlayerEntity игрок, boolean всегда) {
        if (!ServerPlayNetworking.canSend((ServerPlayerEntity)игрок, Зеркало.TYPE)) {
            return;
        }
        long версия = WorldSkills.версияПрофиля(игрок.getUuid());
        if (!всегда && версия >= 0L && версия == ПОСЛАНО.getOrDefault(игрок.getUuid(), -2L) && игрок.server.getTicks() % 100 != 0) {
            return;
        }
        NbtCompound тег = WorldSkills.снимок(игрок.getUuid());
        ПОСЛАНО.put(игрок.getUuid(), версия);
        ServerPlayNetworking.send((ServerPlayerEntity)игрок, new Зеркало(тег));
    }

    private static void применить(ServerPlayerEntity игрок, Действие д) {
        WorldSkills.под(игрок.getUuid());
        try {
            НавыкиСеть.выполнить(д.что(), д.арг());
        }
        catch (RuntimeException сбой) {
            McFriend.LOGGER.warn("Боря: действие навыков {} {} от {} не выполнено: {}", new Object[]{д.что(), д.арг(), игрок.getName().getString(), сбой.toString()});
        }
        finally {
            WorldSkills.назад();
        }
        НавыкиСеть.послать(игрок, false);
    }

    private static void выполнить(String что, List<String> а) {
        switch (что) {
            case "fight.take": {
                FightProgress.взять(а.get(0));
                break;
            }
            case "fight.tier": {
                FightProgress.показатьСтупень(Integer.parseInt(а.get(0)));
                break;
            }
            case "fight.shown": {
                FightProgress.показать(НавыкиСеть.вЧисла(а.get(0)), НавыкиСеть.вСтроки(а.get(1)));
                break;
            }
            case "fight.lock": {
                FightProgress.замокСломан(Boolean.parseBoolean(а.get(0)));
                break;
            }
            case "mine.take": {
                MineProgress.взять(а.get(0));
                break;
            }
            case "mine.tier": {
                MineProgress.показатьСтупень(Integer.parseInt(а.get(0)));
                break;
            }
            case "mine.shown": {
                MineProgress.показать(НавыкиСеть.вЧисла(а.get(0)), НавыкиСеть.вСтроки(а.get(1)));
                break;
            }
            case "mine.window": {
                MineProgress.окноШахтыОткрылось();
                break;
            }
            case "mine.back": {
                MineProgress.вИгре();
                break;
            }
            case "mine.pick": {
                MineProgress.показатьКирку();
                break;
            }
            case "branch.take": {
                BranchPoints.взять(а.get(0), а.get(1), НавыкиСеть.илиNull(а.get(2)));
                break;
            }
            case "borya.take": {
                BoryaProgress.взять(а.get(0), а.get(1));
                break;
            }
            case "tiers.show": {
                SkillTiers.показать(а.get(0), Integer.parseInt(а.get(1)));
                break;
            }
            default: {
                McFriend.LOGGER.warn("Боря: неизвестное действие навыков {}", что);
            }
        }
    }

    private static String илиNull(String s) {
        return "\0".equals(s) ? null : s;
    }

    static String числа(List<Integer> с) {
        if (с == null) {
            return "\0";
        }
        StringBuilder b = new StringBuilder();
        for (Integer i : с) {
            if (b.length() > 0) {
                b.append(',');
            }
            b.append(i);
        }
        return b.toString();
    }

    static String строки(List<String> с) {
        return с == null ? "\0" : String.join((CharSequence)РАЗДЕЛ, с);
    }

    private static List<Integer> вЧисла(String s) {
        ArrayList<Integer> с = new ArrayList<Integer>();
        if (s == null || s.isEmpty() || "\0".equals(s)) {
            return с;
        }
        for (String ч : s.split(",")) {
            с.add(Integer.parseInt(ч.trim()));
        }
        return с;
    }

    private static List<String> вСтроки(String s) {
        if (s == null || s.isEmpty() || "\0".equals(s)) {
            return new ArrayList<String>();
        }
        return new ArrayList<String>(List.of(s.split(РАЗДЕЛ, -1)));
    }

    public record Зеркало(NbtCompound тег) implements FabricPacket
    {
        public static final PacketType<Зеркало> TYPE = PacketType.create(McFriend.id("skills_sync"), Зеркало::прочитать);

        public void write(PacketByteBuf buf) {
            buf.writeNbt(this.тег);
        }

        private static Зеркало прочитать(PacketByteBuf buf) {
            NbtCompound тег = buf.readNbt();
            return new Зеркало(тег == null ? new NbtCompound() : тег);
        }

        public PacketType<?> getType() {
            return TYPE;
        }
    }

    public record Действие(String что, List<String> арг) implements FabricPacket
    {
        public static final PacketType<Действие> TYPE = PacketType.create(McFriend.id("skills_action"), Действие::прочитать);

        public void write(PacketByteBuf buf) {
            buf.writeString(this.что, 64);
            buf.writeVarInt(this.арг.size());
            for (String s : this.арг) {
                buf.writeString(s, 8192);
            }
        }

        private static Действие прочитать(PacketByteBuf buf) {
            String что = buf.readString(64);
            int n = Math.min(buf.readVarInt(), 8);
            ArrayList<String> арг = new ArrayList<String>(n);
            for (int i = 0; i < n; ++i) {
                арг.add(buf.readString(8192));
            }
            return new Действие(что, арг);
        }

        public PacketType<?> getType() {
            return TYPE;
        }
    }
}

