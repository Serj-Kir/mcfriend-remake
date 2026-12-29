/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import java.util.function.Supplier;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;

public final class Атрибуты {
    private static final Приёмник СРАЗУ;
    public static volatile Приёмник приёмник;

    private Атрибуты() {
    }

    public static void зарегистрировать(EntityType<? extends LivingEntity> тип, Supplier<DefaultAttributeContainer.Builder> поставщик) {
        приёмник.принять(тип, поставщик);
    }

    static {
        приёмник = СРАЗУ = (тип, поставщик) -> FabricDefaultAttributeRegistry.register((EntityType)тип, (DefaultAttributeContainer.Builder)((DefaultAttributeContainer.Builder)поставщик.get()));
    }

    public static interface Приёмник {
        public void принять(EntityType<? extends LivingEntity> var1, Supplier<DefaultAttributeContainer.Builder> var2);
    }
}

