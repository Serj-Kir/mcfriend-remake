/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.nodes;

import java.util.function.Predicate;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShearsItem;

final class Rules {
    static final String ЛИШНЕЕ = "лишнее";
    static final String ЕДА = "еда";
    static final String СЪЕДОБНАЯ_ЕДА = "съедобная еда";
    static final String ОТРАВА = "отрава";
    static final String ИНСТРУМЕНТ = "инструмент";
    static final String ЧТО_НИБУДЬ = "что-нибудь";

    private Rules() {
    }

    static Predicate<ItemStack> of(String name) {
        return switch (name) {
            case ЛИШНЕЕ -> stack -> !Rules.mine(stack);
            case ЕДА -> stack -> stack.contains(DataComponentTypes.FOOD);
            case СЪЕДОБНАЯ_ЕДА -> stack -> stack.contains(DataComponentTypes.FOOD) && !Rules.poisons(stack);
            case ОТРАВА -> Rules::poisons;
            case ИНСТРУМЕНТ -> Rules::tool;
            case ЧТО_НИБУДЬ -> stack -> !stack.isEmpty();
            default -> throw new IllegalArgumentException("правила «" + name + "» мод не знает");
        };
    }

    private static boolean poisons(ItemStack stack) {
        return net.donila.friend.compat.ApiCompat.poisons(stack);
    }

    private static boolean tool(ItemStack stack) {
        return net.donila.friend.compat.ItemCompat.isMiningTool(stack)
            || net.donila.friend.compat.ItemCompat.isSword(stack)
            || stack.getItem() instanceof ShearsItem;
    }

    private static boolean mine(ItemStack stack) {
        return Rules.tool(stack) || stack.contains(DataComponentTypes.FOOD);
    }
}

