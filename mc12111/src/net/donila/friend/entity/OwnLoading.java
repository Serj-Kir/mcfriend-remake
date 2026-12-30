/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.PersistentState;

public final class OwnLoading
extends PersistentState {
    private static final String ИМЯ = "mcfriend_own_loading";
    public static final net.minecraft.world.PersistentStateType<OwnLoading> FACTORY = net.donila.friend.compat.PersistentCompat.type(ИМЯ, OwnLoading::new, OwnLoading::load, OwnLoading::writeNbt, null);
    public static final net.minecraft.server.world.ChunkTicketType БИЛЕТ = new net.minecraft.server.world.ChunkTicketType(net.minecraft.server.world.ChunkTicketType.NO_EXPIRATION, net.minecraft.server.world.ChunkTicketType.FOR_LOADING | net.minecraft.server.world.ChunkTicketType.SERIALIZE);
    private static final int БУДИТЬ = 1200;
    public static final net.minecraft.server.world.ChunkTicketType БУДИЛЬНИК = new net.minecraft.server.world.ChunkTicketType(1200L, net.minecraft.server.world.ChunkTicketType.FOR_LOADING | net.minecraft.server.world.ChunkTicketType.SERIALIZE);
    private final Map<UUID, Long> где = new HashMap<UUID, Long>();

    public static OwnLoading of(ServerWorld level) {
        return (OwnLoading)level.getPersistentStateManager().getOrCreate(FACTORY);
    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(OwnLoading::разбудить);
    }

    private static void разбудить(MinecraftServer server) {
        int радиус = Settings.get().ownLoading();
        for (ServerWorld level : server.getWorlds()) {
            for (Map.Entry<UUID, Long> е : OwnLoading.of((ServerWorld)level).где.entrySet()) {
                ChunkPos кусок = new ChunkPos(е.getValue().longValue());
                level.getChunkManager().addTicket(БУДИЛЬНИК, кусок, радиус);
                McFriend.LOGGER.info("Своя прогрузка: бужу место Бори {} в {}, кусок {}", new Object[]{е.getKey(), level.getRegistryKey().getValue(), кусок});
            }
        }
    }

    static void держать(BoryaEntity боря) {
        ServerWorld level = (ServerWorld)боря.getEntityWorld();
        ChunkPos здесь = боря.getChunkPos();
        int радиус = Settings.get().ownLoading();
        if (здесь.equals(боря.билетГде) && радиус == боря.билетРадиус) {
            return;
        }
        ServerChunkManager куски = level.getChunkManager();
        куски.addTicket(БИЛЕТ, здесь, радиус);
        if (боря.билетГде != null) {
            куски.removeTicket(БИЛЕТ, боря.билетГде, боря.билетРадиус);
        }
        боря.билетГде = здесь;
        боря.билетРадиус = радиус;
        OwnLoading данные = OwnLoading.of(level);
        данные.где.put(боря.getUuid(), здесь.toLong());
        данные.markDirty();
    }

    static void отпустить(BoryaEntity боря, Entity.RemovalReason почему) {
        ServerWorld level = (ServerWorld)боря.getEntityWorld();
        if (боря.билетГде != null) {
            level.getChunkManager().removeTicket(БИЛЕТ, боря.билетГде, боря.билетРадиус);
            боря.билетГде = null;
        }
        if (почему == Entity.RemovalReason.UNLOADED_TO_CHUNK || почему == Entity.RemovalReason.UNLOADED_WITH_PLAYER) {
            return;
        }
        OwnLoading данные = OwnLoading.of(level);
        if (данные.где.remove(боря.getUuid()) != null) {
            данные.markDirty();
        }
    }

    /**
     * Помнит ли хоть один мир Борю с этим UUID. Нужно яйцу: запись о хозяине
     * в {@code Появление} может остаться от уже удалённой сущности (например,
     * если яйцо раньше использовали в аду), и тогда яйцо навсегда отвечало
     * «Боря уже с тобой». Живой Боря, даже в незагруженном чанке, остаётся
     * в этом учёте — его чанк разбудит {@link #разбудить}.
     */
    public static boolean помнит(MinecraftServer server, UUID uuid) {
        if (server == null || uuid == null) {
            return false;
        }
        for (ServerWorld level : server.getWorlds()) {
            if (OwnLoading.of(level).где.containsKey(uuid)) {
                return true;
            }
        }
        return false;
    }

    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound все = new NbtCompound();
        for (Map.Entry<UUID, Long> е : this.где.entrySet()) {
            все.putLong(е.getKey().toString(), е.getValue().longValue());
        }
        nbt.put("borya", (NbtElement)все);
        return nbt;
    }

    public static OwnLoading load(NbtCompound tag, RegistryWrapper.WrapperLookup registries) {
        OwnLoading данные = new OwnLoading();
        NbtCompound все = tag.getCompoundOrEmpty("borya");
        for (String ключ : все.getKeys()) {
            try {
                данные.где.put(UUID.fromString(ключ), все.getLong(ключ, 0L));
            }
            catch (IllegalArgumentException illegalArgumentException) {}
        }
        return данные;
    }
}

