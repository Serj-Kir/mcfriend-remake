/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.FriendEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.entity.Атрибуты;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<FriendEntity> FRIEND = (EntityType)Registry.register((Registry)Registries.ENTITY_TYPE, (Identifier)McFriend.id("friend"), EntityType.Builder.create(FriendEntity::new, (SpawnGroup)SpawnGroup.CREATURE).setDimensions(0.6f, 1.8f).build("friend"));
    public static final EntityType<WalkerEntity> WALKER = (EntityType)Registry.register((Registry)Registries.ENTITY_TYPE, (Identifier)McFriend.id("walker"), EntityType.Builder.create(WalkerEntity::new, (SpawnGroup)SpawnGroup.CREATURE).setDimensions(0.6f, 1.8f).build("walker"));
    public static final EntityType<BoryaEntity> BORYA = (EntityType)Registry.register((Registry)Registries.ENTITY_TYPE, (Identifier)McFriend.id("borya"), EntityType.Builder.create(BoryaEntity::new, (SpawnGroup)SpawnGroup.CREATURE).setDimensions(0.6f, 1.8f).maxTrackingRange(10).build("borya"));

    public static void register() {
        Атрибуты.зарегистрировать(FRIEND, () -> FriendEntity.createAttributes());
        Атрибуты.зарегистрировать(WALKER, () -> WalkerEntity.createAttributes());
        Атрибуты.зарегистрировать(BORYA, () -> WalkerEntity.createAttributes());
    }
}
