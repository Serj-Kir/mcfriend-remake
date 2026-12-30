package net.donila.friend.compat;

import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateType;

/** Мост от старого PersistentState.Type к PersistentStateType + Codec в 1.21.11. */
public final class PersistentCompat {
    private PersistentCompat() {
    }

    @FunctionalInterface
    public interface Loader<T> {
        T load(NbtCompound tag, RegistryWrapper.WrapperLookup lookup);
    }

    @FunctionalInterface
    public interface Writer<T> {
        NbtCompound write(T state, NbtCompound tag, RegistryWrapper.WrapperLookup lookup);
    }

    public static <T extends PersistentState> PersistentStateType<T> type(
            String id, Supplier<T> constructor, Loader<T> loader, Writer<T> writer, DataFixTypes fix) {
        Codec<T> codec = NbtCompound.CODEC.xmap(
            tag -> loader.load(tag, null),
            state -> writer.write(state, new NbtCompound(), null)
        );
        return new PersistentStateType<>(id, constructor, codec, fix);
    }
}
