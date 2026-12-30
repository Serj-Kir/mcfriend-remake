/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.minecraft.entity.ExperienceOrbEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value={ExperienceOrbEntity.class})
public interface OrbAccess {
    @Invoker(value="setValue")
    public void mcfriend$опыт(int var1);
}

