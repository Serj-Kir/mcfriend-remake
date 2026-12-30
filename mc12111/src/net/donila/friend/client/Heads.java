/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

@Environment(value=EnvType.CLIENT)
public final class Heads {
    private Heads() {
    }

    public static Vec3d где(Entity кто, float доля) {
        if (!(кто instanceof LivingEntity живой) || живой.isBaby()) {
            return null;
        }
        return живой.getLerpedPos(доля).add(0.0, живой.getStandingEyeHeight(), 0.0);
    }
}
