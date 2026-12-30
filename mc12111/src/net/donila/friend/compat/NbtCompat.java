package net.donila.friend.compat;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Uuids;

/** Совместимость NBT-хелперов UUID, убранных из NbtCompound в 1.21.11. */
public final class NbtCompat {
    private NbtCompat() {
    }

    public static void putUuid(NbtCompound nbt, String key, UUID id) {
        if (id == null) {
            nbt.remove(key);
        } else {
            nbt.putIntArray(key, Uuids.toIntArray(id));
        }
    }

    public static boolean containsUuid(NbtCompound nbt, String key) {
        return nbt.getIntArray(key).isPresent();
    }

    public static UUID getUuid(NbtCompound nbt, String key) {
        return nbt.getIntArray(key).map(Uuids::toUuid).orElse(null);
    }

    public static net.minecraft.nbt.NbtElement encodeStack(ItemStack stack, RegistryWrapper.WrapperLookup lookup) {
        if (stack == null || stack.isEmpty()) {
            return new NbtCompound();
        }
        net.minecraft.registry.RegistryOps<net.minecraft.nbt.NbtElement> ops =
            lookup.getOps(net.minecraft.nbt.NbtOps.INSTANCE);
        return ItemStack.CODEC.encodeStart(ops, stack).result().orElseGet(NbtCompound::new);
    }

    public static java.util.Optional<ItemStack> decodeStack(RegistryWrapper.WrapperLookup lookup, net.minecraft.nbt.NbtElement element) {
        if (lookup == null || element == null) {
            return java.util.Optional.empty();
        }
        net.minecraft.registry.RegistryOps<net.minecraft.nbt.NbtElement> ops =
            lookup.getOps(net.minecraft.nbt.NbtOps.INSTANCE);
        return ItemStack.CODEC.parse(ops, element).result();
    }

    public static NbtCompound writeEntity(Entity entity, NbtCompound target) {
        net.minecraft.storage.NbtWriteView view = net.minecraft.storage.NbtWriteView.create(
            net.minecraft.util.ErrorReporter.EMPTY, entity.getRegistryManager());
        entity.saveData(view);
        NbtCompound out = view.getNbt();
        for (String key : out.getKeys()) {
            net.minecraft.nbt.NbtElement el = out.get(key);
            if (el != null) {
                target.put(key, el);
            }
        }
        return target;
    }

    public static void readEntity(Entity entity, NbtCompound nbt) {
        net.minecraft.storage.ReadView view = net.minecraft.storage.NbtReadView.create(
            net.minecraft.util.ErrorReporter.EMPTY, entity.getRegistryManager(), nbt);
        entity.readData(view);
    }
}
