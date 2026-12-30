package net.donila.friend.compat;

import net.minecraft.command.permission.Permission;
import net.minecraft.command.permission.PermissionLevel;
import net.minecraft.command.permission.PermissionSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.attribute.EnvironmentAttributes;

/** Мелкие мосты к изменившимся API 1.21.11. */
public final class ApiCompat {
    private ApiCompat() {
    }

    public static MinecraftServer server(Entity entity) {
        if (entity == null) {
            return null;
        }
        return entity.getEntityWorld() instanceof ServerWorld world ? world.getServer() : null;
    }

    public static ItemEntity dropStack(Entity entity, ItemStack stack) {
        if (entity == null || stack == null || stack.isEmpty()) {
            return null;
        }
        return entity.getEntityWorld() instanceof ServerWorld world ? entity.dropStack(world, stack) : null;
    }

    public static boolean hasPermission(PermissionSource source, int level) {
        if (source == null) {
            return false;
        }
        return source.getPermissions().hasPermission(new Permission.Level(PermissionLevel.fromLevel(level)));
    }

    public static boolean damage(LivingEntity target, DamageSource source, float amount) {
        if (target == null) {
            return false;
        }
        return target.getEntityWorld() instanceof ServerWorld world && target.damage(world, source, amount);
    }

    public static boolean ultrawarm(World world) {
        if (world == null) {
            return false;
        }
        return Boolean.TRUE.equals(world.getDimension().attributes().apply(EnvironmentAttributes.WATER_EVAPORATES_GAMEPLAY, false));
    }

    public static void sendMessage(net.minecraft.entity.player.PlayerEntity player, net.minecraft.text.Text text) {
        if (player != null) {
            player.sendMessage(text, false);
        }
    }

    public static boolean poisons(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        net.minecraft.component.type.ConsumableComponent consumable = stack.get(net.minecraft.component.DataComponentTypes.CONSUMABLE);
        if (consumable == null) {
            return false;
        }
        for (net.minecraft.item.consume.ConsumeEffect effect : consumable.onConsumeEffects()) {
            if (!(effect instanceof net.minecraft.item.consume.ApplyEffectsConsumeEffect applied)) {
                continue;
            }
            for (net.minecraft.entity.effect.StatusEffectInstance inst : applied.effects()) {
                if (!inst.getEffectType().value().isBeneficial()) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void playSoundToPlayer(net.minecraft.entity.player.PlayerEntity player,
            net.minecraft.sound.SoundEvent sound, net.minecraft.sound.SoundCategory category, float volume, float pitch) {
        if (player == null || sound == null) {
            return;
        }
        if (player instanceof net.minecraft.server.network.ServerPlayerEntity serverPlayer) {
            net.minecraft.registry.entry.RegistryEntry<net.minecraft.sound.SoundEvent> entry =
                net.minecraft.registry.entry.RegistryEntry.of(sound);
            serverPlayer.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket(
                entry, category, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), volume, pitch, serverPlayer.getRandom().nextLong()));
        } else {
            player.playSound(sound, volume, pitch);
        }
    }

    public static boolean disablesShield(LivingEntity attacker) {
        return attacker != null && (attacker.getMainHandStack().isIn(net.minecraft.registry.tag.ItemTags.AXES)
            || attacker.getOffHandStack().isIn(net.minecraft.registry.tag.ItemTags.AXES));
    }

    public static boolean teleport(Entity entity, ServerWorld world, double x, double y, double z, float yaw, float pitch) {
        return entity != null && entity.teleport(world, x, y, z, java.util.Set.of(), yaw, pitch, true);
    }

    public static net.minecraft.util.math.BlockPos spawnPos(net.minecraft.entity.player.PlayerEntity player) {
        if (player instanceof net.minecraft.server.network.ServerPlayerEntity serverPlayer) {
            var respawn = serverPlayer.getRespawn();
            return respawn == null ? null : respawn.respawnData().getPos();
        }
        return null;
    }

    public static net.minecraft.registry.RegistryKey<World> spawnDimension(net.minecraft.entity.player.PlayerEntity player) {
        if (player instanceof net.minecraft.server.network.ServerPlayerEntity serverPlayer) {
            var respawn = serverPlayer.getRespawn();
            return respawn == null ? null : respawn.respawnData().getDimension();
        }
        return null;
    }

    public static int moonPhase(World world) {
        return world.getEnvironmentAttributes().getAttributeValue(net.minecraft.world.attribute.EnvironmentAttributes.MOON_PHASE_VISUAL).getIndex();
    }

    public static float skyAngle(World world) {
        return world.getEnvironmentAttributes().getAttributeValue(net.minecraft.world.attribute.EnvironmentAttributes.SUN_ANGLE_VISUAL);
    }

    public static PlayerEntity closestPlayer(World world, net.minecraft.entity.ai.TargetPredicate predicate, LivingEntity source, double x, double y, double z) {
        if (!(world instanceof ServerWorld serverWorld)) {
            return null;
        }
        PlayerEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (net.minecraft.server.network.ServerPlayerEntity player : serverWorld.getPlayers()) {
            if (!predicate.test(serverWorld, source, player)) {
                continue;
            }
            double dist = player.squaredDistanceTo(x, y, z);
            if (dist < bestDist) {
                bestDist = dist;
                best = player;
            }
        }
        return best;
    }

    public static <T extends LivingEntity> T closestEntity(World world, java.util.List<? extends T> candidates,
            net.minecraft.entity.ai.TargetPredicate predicate, LivingEntity source, double x, double y, double z) {
        if (!(world instanceof ServerWorld serverWorld)) {
            return null;
        }
        T best = null;
        double bestDist = Double.MAX_VALUE;
        for (T candidate : candidates) {
            if (!predicate.test(serverWorld, source, candidate)) {
                continue;
            }
            double dist = candidate.squaredDistanceTo(x, y, z);
            if (dist < bestDist) {
                bestDist = dist;
                best = candidate;
            }
        }
        return best;
    }

    public static boolean tryAttack(MobEntity mob, Entity target) {
        return mob.getEntityWorld() instanceof ServerWorld world && mob.tryAttack(world, target);
    }

    public static int fuelTicks(World world, Item item) {
        if (world == null || item == null) {
            return 0;
        }
        net.minecraft.item.FuelRegistry registry = net.minecraft.item.FuelRegistry.createDefault(
            world.getRegistryManager(), net.minecraft.resource.featuretoggle.FeatureFlags.VANILLA_FEATURES);
        return registry.getFuelTicks(new ItemStack(item));
    }

    public static boolean isFuel(World world, ItemStack stack) {
        if (world == null || stack == null || stack.isEmpty()) {
            return false;
        }
        net.minecraft.item.FuelRegistry registry = net.minecraft.item.FuelRegistry.createDefault(
            world.getRegistryManager(), net.minecraft.resource.featuretoggle.FeatureFlags.VANILLA_FEATURES);
        return registry.isFuel(stack);
    }
}
