/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class ЗаказДобычиМеню
extends ScreenHandler {
    public static final ScreenHandlerType<ЗаказДобычиМеню> ТИП = (ScreenHandlerType)Registry.register((Registry)Registries.SCREEN_HANDLER, (Identifier)McFriend.id("mine_order"), new ScreenHandlerType(ЗаказДобычиМеню::new, FeatureFlags.VANILLA_FEATURES));
    private final SimpleInventory образец = new SimpleInventory(1);
    private final BoryaEntity боря;

    public ЗаказДобычиМеню(int id, PlayerInventory твой) {
        this(id, твой, null);
    }

    public ЗаказДобычиМеню(int id, PlayerInventory твой, BoryaEntity боря) {
        super(ТИП, id);
        int i;
        this.боря = боря;
        this.addSlot(new Slot((Inventory)this.образец, 0, 148, 35){

            public boolean canInsert(ItemStack stack) {
                return stack.getItem() instanceof BlockItem;
            }
        });
        for (i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot((Inventory)твой, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        for (i = 0; i < 9; ++i) {
            this.addSlot(new Slot((Inventory)твой, i, 8 + i * 18, 142));
        }
    }

    public boolean естьОбразец() {
        ItemStack s = this.образец.getStack(0);
        return !s.isEmpty() && s.getItem() instanceof BlockItem;
    }

    public String блок() {
        ItemStack s = this.образец.getStack(0);
        if (s.isEmpty() || !(s.getItem() instanceof BlockItem)) {
            return "stone";
        }
        return Registries.BLOCK.getId(((BlockItem)s.getItem()).getBlock()).getPath();
    }

    public boolean canUse(PlayerEntity player) {
        return this.боря == null || this.боря.мой(player) && player.isAlive() && !player.isSpectator() && player.squaredDistanceTo((Entity)this.боря) <= 64.0;
    }

    public ItemStack quickMove(PlayerEntity player, int slot) {
        return ItemStack.EMPTY;
    }

    public void onClosed(PlayerEntity player) {
        if (!player.getWorld().isClient && !this.образец.getStack(0).isEmpty()) {
            player.getInventory().offerOrDrop(this.образец.getStack(0));
        }
        super.onClosed(player);
    }

    public static void заказать(ServerPlayerEntity игрок, BoryaEntity боря, String блок, int надо, boolean отмена) {
        if (отмена) {
            боря.заказДобычи().сбросить();
        } else {
            боря.заказДобычи().начать(игрок.getUuid(), блок, надо);
        }
    }

    public static void register() {
    }
}

