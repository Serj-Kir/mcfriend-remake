package net.donila.friend.compat;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.ItemTags;

/** Определение инструментов, их материала и брони через компоненты/теги 1.21.11. */
public final class ItemCompat {
    private ItemCompat() {
    }

    public static net.minecraft.item.Item.Settings settings(String path) {
        return new net.minecraft.item.Item.Settings().registryKey(
            net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.ITEM,
                net.donila.friend.McFriend.id(path)));
    }

    private static String path(ItemStack stack) {
        return stack == null || stack.isEmpty() ? "" : Registries.ITEM.getId(stack.getItem()).getPath();
    }

    public static boolean isTool(ItemStack stack) {
        return stack != null && !stack.isEmpty()
            && (stack.contains(DataComponentTypes.TOOL)
                || stack.isIn(ItemTags.PICKAXES) || stack.isIn(ItemTags.AXES)
                || stack.isIn(ItemTags.SHOVELS) || stack.isIn(ItemTags.HOES)
                || stack.isIn(ItemTags.SWORDS));
    }

    public static boolean isSword(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.isIn(ItemTags.SWORDS);
    }

    public static boolean isPickaxe(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.isIn(ItemTags.PICKAXES);
    }

    public static boolean isAxe(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.isIn(ItemTags.AXES);
    }

    public static boolean isMiningTool(ItemStack stack) {
        return stack != null && !stack.isEmpty()
            && (stack.isIn(ItemTags.PICKAXES) || stack.isIn(ItemTags.AXES)
                || stack.isIn(ItemTags.SHOVELS) || stack.isIn(ItemTags.HOES));
    }

    public static boolean isArmor(ItemStack stack) {
        return stack != null && !stack.isEmpty()
            && (stack.isIn(ItemTags.HEAD_ARMOR) || stack.isIn(ItemTags.CHEST_ARMOR)
                || stack.isIn(ItemTags.LEG_ARMOR) || stack.isIn(ItemTags.FOOT_ARMOR));
    }

    public static EquipmentSlot armorSlot(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        EquippableComponent eq = stack.get(DataComponentTypes.EQUIPPABLE);
        return eq == null ? null : eq.slot();
    }

    public static boolean isGoldTool(ItemStack stack) {
        return path(stack).startsWith("golden_");
    }

    public static boolean isWoodTool(ItemStack stack) {
        return path(stack).startsWith("wooden_");
    }

    public static int toolTierBase(ItemStack stack) {
        String p = path(stack);
        if (p.startsWith("wooden_")) return 1;
        if (p.startsWith("stone_") || p.startsWith("golden_") || p.startsWith("copper_")) return 2;
        if (p.startsWith("iron_")) return 3;
        if (p.startsWith("diamond_")) return 4;
        return 5;
    }

    public static int toolTierSword(ItemStack stack) {
        String p = path(stack);
        if (p.startsWith("wooden_")) return 1;
        if (p.startsWith("stone_") || p.startsWith("copper_")) return 2;
        if (p.startsWith("iron_") || p.startsWith("golden_")) return 3;
        if (p.startsWith("diamond_")) return 4;
        return 5;
    }

    public static double toolAttackDamage(ItemStack stack) {
        String p = path(stack);
        if (p.startsWith("wooden_") || p.startsWith("golden_")) return 4.0;
        if (p.startsWith("stone_") || p.startsWith("copper_")) return 5.0;
        if (p.startsWith("iron_")) return 6.0;
        if (p.startsWith("diamond_")) return 7.0;
        if (p.startsWith("netherite_")) return 8.0;
        return 4.0;
    }

    public static String toolName(ItemStack stack, boolean masculine) {
        String p = path(stack);
        if (p.startsWith("wooden_")) return masculine ? "деревянный" : "деревянная";
        if (p.startsWith("stone_")) return masculine ? "каменный" : "каменная";
        if (p.startsWith("copper_")) return masculine ? "медный" : "медная";
        if (p.startsWith("iron_")) return masculine ? "железный" : "железная";
        if (p.startsWith("golden_")) return masculine ? "золотой" : "золотая";
        if (p.startsWith("diamond_")) return masculine ? "алмазный" : "алмазная";
        return masculine ? "незеритовый" : "незеритовая";
    }

    public static int armorTier(ItemStack stack) {
        String p = path(stack);
        if (p.startsWith("leather_") || p.startsWith("chainmail_") || p.startsWith("turtle_")) return 1;
        if (p.startsWith("copper_") || p.startsWith("iron_") || p.startsWith("golden_")) return 2;
        if (p.startsWith("diamond_")) return 3;
        return 4;
    }

    public static String armorName(ItemStack stack) {
        String p = path(stack);
        if (p.startsWith("leather_")) return "кожаная";
        if (p.startsWith("chainmail_")) return "кольчужная";
        if (p.startsWith("copper_")) return "медная";
        if (p.startsWith("iron_")) return "железная";
        if (p.startsWith("golden_")) return "золотая";
        if (p.startsWith("diamond_")) return "алмазная";
        if (p.startsWith("netherite_")) return "незеритовая";
        return "";
    }

    private static double attribute(ItemStack stack, net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.attribute.EntityAttribute> attribute) {
        if (stack == null || stack.isEmpty()) {
            return 0.0;
        }
        AttributeModifiersComponent mods = stack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
        if (mods == null) {
            return 0.0;
        }
        EquipmentSlot slot = armorSlot(stack);
        if (slot == null) {
            return 0.0;
        }
        return mods.applyOperations(attribute, 0.0, slot);
    }

    public static double armorProtection(ItemStack stack) {
        return attribute(stack, EntityAttributes.ARMOR);
    }

    public static double armorToughness(ItemStack stack) {
        return attribute(stack, EntityAttributes.ARMOR_TOUGHNESS);
    }
}
