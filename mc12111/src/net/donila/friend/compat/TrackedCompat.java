package net.donila.friend.compat;

import net.minecraft.entity.data.TrackedDataHandler;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.codec.PacketCodecs;

/** NBT-обработчик DataTracker (в 1.21.11 встроенный NBT_COMPOUND убран). */
public final class TrackedCompat {
    public static final TrackedDataHandler<NbtCompound> NBT = TrackedDataHandler.create(PacketCodecs.NBT_COMPOUND);

    static {
        TrackedDataHandlerRegistry.register(NBT);
    }

    private TrackedCompat() {
    }
}
