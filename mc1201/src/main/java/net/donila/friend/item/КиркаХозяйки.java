/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;

import java.util.List;
import net.donila.friend.skills.MineProgress;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class КиркаХозяйки {
    private static final String МЕТКА = "mcfriend_kirka_hozyaiki";
    public static final int БЛОКОВ = 40;
    public static final int ТРЕЩИТ = 5;

    private КиркаХозяйки() {
    }

    public static ItemStack новая() {
        ItemStack s = new ItemStack((ItemConvertible)Items.WOODEN_PICKAXE);
        s.setCustomName(Text.literal((String)"Кирка прежней хозяйки"));
        NbtList lore = new NbtList();
        lore.add(NbtString.of(Text.Serializer.toJson(Text.literal((String)"Досталась Боре от прежней хозяйки. Совсем старая.").styled(стиль -> стиль.withColor(Formatting.GRAY).withItalic(Boolean.valueOf(false))))));
        s.getOrCreateSubNbt("display").put("Lore", lore);
        s.getOrCreateNbt().putBoolean(МЕТКА, true);
        s.setDamage(Math.max(0, s.getMaxDamage() - 40));
        return s;
    }

    public static boolean она(ItemStack s) {
        if (s.isEmpty() || !s.isOf(Items.WOODEN_PICKAXE)) {
            return false;
        }
        return s.getNbt() != null && s.getNbt().getBoolean(МЕТКА);
    }

    public static boolean спрятана(ItemStack s) {
        return КиркаХозяйки.она(s) && !MineProgress.взят("к1");
    }

    public static int осталось(ItemStack s) {
        return s.getMaxDamage() - s.getDamage();
    }
}

