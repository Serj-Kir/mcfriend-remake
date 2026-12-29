/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.build;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.build.Проект;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;

public final class Стройки {
    private final List<Проект> проекты = new ArrayList<Проект>();

    public List<Проект> все() {
        return this.проекты;
    }

    public Проект первый() {
        for (Проект п : this.проекты) {
            if (п.готов()) continue;
            return п;
        }
        return null;
    }

    public void заказать(Проект проект) {
        this.проекты.add(проект);
    }

    public void убрать(Проект проект) {
        this.проекты.remove(проект);
    }

    public void clear() {
        this.проекты.clear();
    }

    public void save(NbtCompound nbt) {
        NbtList list = new NbtList();
        for (Проект п : this.проекты) {
            list.add(п.writeNbt());
        }
        nbt.put("Стройки", (NbtElement)list);
    }

    public void load(NbtCompound nbt) {
        this.проекты.clear();
        if (!nbt.contains("Стройки")) {
            return;
        }
        NbtList list = nbt.getList("Стройки", 10);
        for (int i = 0; i < list.size(); ++i) {
            Проект п = Проект.readNbt(list.getCompound(i));
            if (п == null) continue;
            this.проекты.add(п);
        }
    }
}

