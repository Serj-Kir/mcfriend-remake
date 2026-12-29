/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.net;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.task.Foe;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public record RescueMarkers(Identifier dimension, List<Marker> markers) implements FabricPacket
{
    public static final int MAX_MARKERS = 8;
    public static final PacketType<RescueMarkers> TYPE = PacketType.create(McFriend.id("rescue_markers"), RescueMarkers::read);

    public RescueMarkers {
        markers = List.copyOf(markers);
    }

    public PacketType<?> getType() {
        return TYPE;
    }

    public void write(PacketByteBuf buf) {
        buf.writeIdentifier(this.dimension);
        buf.writeVarInt(this.markers.size());
        for (Marker marker : this.markers) {
            buf.writeBlockPos(marker.pos());
            buf.writeBoolean(marker.faint());
        }
    }

    private static RescueMarkers read(PacketByteBuf buf) {
        Identifier dim = buf.readIdentifier();
        int n = Math.max(0, Math.min(buf.readVarInt(), 8));
        ArrayList<Marker> markers = new ArrayList<Marker>(n);
        for (int i = 0; i < n; ++i) {
            markers.add(new Marker(buf.readBlockPos(), buf.readBoolean()));
        }
        return new RescueMarkers(dim, markers);
    }

    public static Marker markerFor(ServerPlayerEntity player, BoryaEntity who) {
        if (player == null || !who.мой((PlayerEntity)player) || player.getWorld() != who.getWorld()) {
            return null;
        }
        boolean faint = who.вОбмороке();
        if (!faint && !Foe.спрятался(who)) {
            return null;
        }
        return new Marker(who.getBlockPos().toImmutable(), faint);
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(RescueMarkers::tick);
    }

    private static void tick(MinecraftServer server) {
        if (server.getTicks() % 10 != 0) {
            return;
        }
        for (ServerWorld world : server.getWorlds()) {
            if (world.getPlayers().isEmpty()) continue;
            HashMap<UUID, List<Marker>> grouped = new HashMap<UUID, List<Marker>>();
            for (BoryaEntity who : world.getEntitiesByType(ModEntities.BORYA, b -> b.isAlive() && b.хозяин() != null)) {
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(who.хозяин());
                Marker marker = RescueMarkers.markerFor(player, who);
                if (marker == null) continue;
                List<Marker> list = grouped.computeIfAbsent(player.getUuid(), id -> new ArrayList<Marker>());
                list.add(marker);
                if (list.size() <= 8) continue;
                list.sort(Comparator.comparingDouble((Marker m) -> player.squaredDistanceTo(Vec3d.ofCenter((Vec3i)m.pos()))));
                list.remove(list.size() - 1);
            }
            for (ServerPlayerEntity player : world.getPlayers()) {
                if (!ServerPlayNetworking.canSend((ServerPlayerEntity)player, TYPE)) continue;
                ServerPlayNetworking.send((ServerPlayerEntity)player, new RescueMarkers(world.getRegistryKey().getValue(), grouped.getOrDefault(player.getUuid(), List.of())));
            }
        }
    }

    public record Marker(BlockPos pos, boolean faint) {
    }
}

