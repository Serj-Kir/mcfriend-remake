/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.skills;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.donila.friend.skills.BoryaProgress;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

public final class WorldSkills
extends PersistentState {
    private static final String ИМЯ = "mcfriend_skills";
    private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
    private static final List<String> ИНСТРУМЕНТЫ_НА_СТЕНДЕ = List.of("borya.и1", "borya.и2", "borya.и3", "borya.и4", "borya.и5");
    private static volatile WorldSkills КОРЕНЬ;
    private static volatile WorldSkills сейчас;
    private static final ThreadLocal<WorldSkills> ВЫБРАН;
    private static final ThreadLocal<ArrayDeque<WorldSkills>> СТЕК;
    volatile List<String> открытые = List.of();
    volatile int очкиБоя;
    volatile int уровеньБоя;
    volatile int опытБоя;
    volatile List<Integer> стенкиПоказаны;
    volatile List<String> узлыПоказаны;
    volatile Integer ступеньБояПоказана;
    volatile boolean замокБояСломан;
    volatile long прожито = -1L;
    volatile long часыБыли = -1L;
    volatile int очкиБориВзято;
    volatile int очкиБориПоказано;
    volatile Integer ступеньБориПоказана;
    volatile int очкиШахты;
    volatile int уровеньШахты;
    volatile int опытШахты;
    volatile List<Integer> стенкиШахтыПоказаны;
    volatile List<String> узлыШахтыПоказаны;
    volatile Integer ступеньШахтыПоказана;
    volatile boolean киркаШахтыПоказана;
    volatile long вместеВШахте;
    volatile List<String> рудыУчёбы = List.of();
    volatile long версия;
    volatile boolean первыйУголь;
    volatile boolean первоеЖелезо;
    volatile boolean первыйЛазурит;
    volatile List<String> первыеРуды = List.of();
    volatile boolean первоеКопаниеЖдёт;
    volatile long окноШахтыОткрылосьМс;
    volatile boolean вернулсяВИгру;
    volatile long первоеКопаниеЖдётСМс;
    volatile int ступеньСада;
    volatile int ступеньСтада;
    volatile int ступеньСтройки;
    volatile int очкиСтройки;
    volatile int ступеньДружбы;
    volatile int очкиСада;
    volatile int очкиСтада;
    volatile int очкиДружбы;
    private final Map<UUID, WorldSkills> профили = new LinkedHashMap<UUID, WorldSkills>();
    private WorldSkills мойКорень;
    private UUID чей;
    private boolean наследие;
    private static final WorldSkills ЗЕРКАЛО;
    public static volatile BiConsumer<String, List<String>> ОТПРАВКА;
    static final String НЕТ = "\0";

    private WorldSkills() {
    }

    private static WorldSkills новая() {
        WorldSkills п = new WorldSkills();
        if (СТЕНД) {
            п.открытые = ИНСТРУМЕНТЫ_НА_СТЕНДЕ;
        }
        п.стартовые();
        return п;
    }

    private void стартовые() {
        if (this.открытые.contains("build.oak_log")) {
            return;
        }
        ArrayList<String> новые = new ArrayList<String>(this.открытые);
        новые.add("build.oak_log");
        this.открытые = List.copyOf(новые);
        this.изменено();
    }

    public static WorldSkills get() {
        WorldSkills выбран = ВЫБРАН.get();
        return выбран != null ? выбран : сейчас;
    }

    public static void под(UUID чей) {
        СТЕК.get().push(WorldSkills.get());
        ВЫБРАН.set(КОРЕНЬ.профиль(чей));
    }

    public static void назад() {
        WorldSkills прежний;
        ArrayDeque<WorldSkills> стек = СТЕК.get();
        WorldSkills worldSkills = прежний = стек.isEmpty() ? сейчас : стек.pop();
        if (прежний == сейчас) {
            ВЫБРАН.remove();
        } else {
            ВЫБРАН.set(прежний);
        }
    }

    public static void держать(UUID чей) {
        ВЫБРАН.set(КОРЕНЬ.профиль(чей));
    }

    public static void держатьЗеркало() {
        ВЫБРАН.set(ЗЕРКАЛО);
    }

    public static void принятьЗеркало(NbtCompound тег) {
        ЗЕРКАЛО.прочитать(тег);
    }

    public static void сброситьЗеркало() {
        new WorldSkills().скопироватьВ(ЗЕРКАЛО);
    }

    static void наСервер(String что, Object ... арг) {
        BiConsumer<String, List<String>> отправка = ОТПРАВКА;
        if (отправка == null || ВЫБРАН.get() != ЗЕРКАЛО) {
            return;
        }
        ArrayList<String> с = new ArrayList<String>(арг.length);
        for (Object a : арг) {
            с.add(a == null ? НЕТ : String.valueOf(a));
        }
        отправка.accept(что, с);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static long версияПрофиля(UUID чей) {
        WorldSkills к = КОРЕНЬ;
        if (к == null) {
            return -1L;
        }
        WorldSkills worldSkills = к;
        synchronized (worldSkills) {
            WorldSkills п = к.профили.get(чей);
            return п == null ? -1L : п.версия;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static NbtCompound снимок(UUID чей) {
        WorldSkills п;
        WorldSkills к;
        WorldSkills worldSkills = к = КОРЕНЬ;
        synchronized (worldSkills) {
            п = к.профили.get(чей);
        }
        if (п == null) {
            п = new WorldSkills();
            п.стартовые();
        }
        NbtCompound тег = new NbtCompound();
        п.тело(тег);
        return тег;
    }

    public static void заХозяина(UUID чей, Runnable дело) {
        WorldSkills.под(чей);
        try {
            дело.run();
        }
        finally {
            WorldSkills.назад();
        }
    }

    public static UUID чей() {
        return WorldSkills.get().чей;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static List<WorldSkills> все() {
        WorldSkills к = КОРЕНЬ;
        ArrayList<WorldSkills> с = new ArrayList<WorldSkills>();
        с.add(к);
        WorldSkills worldSkills = к;
        synchronized (worldSkills) {
            с.addAll(к.профили.values());
        }
        return с;
    }

    private synchronized WorldSkills профиль(UUID чей) {
        if (чей == null) {
            return this;
        }
        WorldSkills п = this.профили.get(чей);
        if (п != null) {
            return п;
        }
        п = new WorldSkills();
        п.мойКорень = this;
        п.чей = чей;
        if (this.наследие) {
            this.скопироватьВ(п);
            this.наследие = false;
            this.статьПустым();
        }
        this.профили.put(чей, п);
        п.стартовые();
        this.markDirty();
        return п;
    }

    private void статьПустым() {
        WorldSkills свежий = new WorldSkills();
        свежий.стартовые();
        свежий.скопироватьВ(this);
        this.наследие = false;
    }

    private void скопироватьВ(WorldSkills к) {
        к.открытые = this.открытые;
        к.очкиБоя = this.очкиБоя;
        к.уровеньБоя = this.уровеньБоя;
        к.опытБоя = this.опытБоя;
        к.стенкиПоказаны = this.стенкиПоказаны;
        к.узлыПоказаны = this.узлыПоказаны;
        к.ступеньБояПоказана = this.ступеньБояПоказана;
        к.замокБояСломан = this.замокБояСломан;
        к.прожито = this.прожито;
        к.часыБыли = this.часыБыли;
        к.очкиБориВзято = this.очкиБориВзято;
        к.очкиБориПоказано = this.очкиБориПоказано;
        к.ступеньБориПоказана = this.ступеньБориПоказана;
        к.очкиШахты = this.очкиШахты;
        к.уровеньШахты = this.уровеньШахты;
        к.опытШахты = this.опытШахты;
        к.стенкиШахтыПоказаны = this.стенкиШахтыПоказаны;
        к.узлыШахтыПоказаны = this.узлыШахтыПоказаны;
        к.ступеньШахтыПоказана = this.ступеньШахтыПоказана;
        к.киркаШахтыПоказана = this.киркаШахтыПоказана;
        к.вместеВШахте = this.вместеВШахте;
        к.рудыУчёбы = this.рудыУчёбы;
        к.первыйУголь = this.первыйУголь;
        к.первоеЖелезо = this.первоеЖелезо;
        к.первыйЛазурит = this.первыйЛазурит;
        к.первыеРуды = this.первыеРуды;
        к.первоеКопаниеЖдёт = this.первоеКопаниеЖдёт;
        к.окноШахтыОткрылосьМс = this.окноШахтыОткрылосьМс;
        к.вернулсяВИгру = this.вернулсяВИгру;
        к.первоеКопаниеЖдётСМс = this.первоеКопаниеЖдётСМс;
        к.ступеньСада = this.ступеньСада;
        к.ступеньСтада = this.ступеньСтада;
        к.ступеньСтройки = this.ступеньСтройки;
        к.очкиСтройки = this.очкиСтройки;
        к.ступеньДружбы = this.ступеньДружбы;
        к.очкиСада = this.очкиСада;
        к.очкиСтада = this.очкиСтада;
        к.очкиДружбы = this.очкиДружбы;
    }

    public static void register() {
        ServerWorldEvents.LOAD.register((сервер, мир) -> {
            if (мир.getRegistryKey() == World.OVERWORLD) {
                WorldSkills.открыт(мир);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(сервер -> {
            сейчас = КОРЕНЬ = new WorldSkills();
            ВЫБРАН.remove();
            СТЕК.get().clear();
        });
        ServerTickEvents.END_SERVER_TICK.register(сервер -> BoryaProgress.тик(сервер.getOverworld()));
    }

    private static void открыт(ServerWorld мир) {
        сейчас = КОРЕНЬ = (WorldSkills)мир.getPersistentStateManager().getOrCreate(WorldSkills::load, WorldSkills::новая, ИМЯ);
        ВЫБРАН.remove();
        СТЕК.get().clear();
        КОРЕНЬ.стартовые();
    }

    void изменено() {
        ++this.версия;
        if (this.мойКорень != null) {
            this.мойКорень.markDirty();
        } else if (this == КОРЕНЬ) {
            this.markDirty();
        }
    }

    private static WorldSkills load(NbtCompound тег) {
        WorldSkills п = new WorldSkills();
        п.прочитать(тег);
        if (тег.contains("профили")) {
            NbtCompound все = тег.getCompound("профили");
            for (String ключ : все.getKeys()) {
                try {
                    UUID чей = UUID.fromString(ключ);
                    WorldSkills профиль = new WorldSkills();
                    профиль.прочитать(все.getCompound(ключ));
                    профиль.мойКорень = п;
                    профиль.чей = чей;
                    п.профили.put(чей, профиль);
                }
                catch (IllegalArgumentException illegalArgumentException) {}
            }
        } else {
            п.наследие = true;
        }
        return п;
    }

    private void прочитать(NbtCompound тег) {
        this.открытые = WorldSkills.строки(тег, "открытые");
        this.очкиБоя = тег.getInt("очкиБоя");
        this.уровеньБоя = тег.getInt("уровеньБоя");
        this.опытБоя = тег.getInt("опытБоя");
        this.стенкиПоказаны = тег.contains("стенкиПоказаны") ? WorldSkills.числа(тег, "стенкиПоказаны") : null;
        this.узлыПоказаны = тег.contains("узлыПоказаны") ? WorldSkills.строки(тег, "узлыПоказаны") : null;
        this.ступеньБояПоказана = тег.contains("ступеньБояПоказана") ? Integer.valueOf(тег.getInt("ступеньБояПоказана")) : null;
        this.замокБояСломан = тег.getBoolean("замокБояСломан");
        this.прожито = тег.contains("прожито") ? тег.getLong("прожито") : -1L;
        this.часыБыли = тег.contains("часыБыли") ? тег.getLong("часыБыли") : -1L;
        this.очкиБориВзято = тег.getInt("очкиБориВзято");
        this.очкиБориПоказано = тег.getInt("очкиБориПоказано");
        this.ступеньБориПоказана = тег.contains("ступеньБориПоказана") ? Integer.valueOf(тег.getInt("ступеньБориПоказана")) : null;
        this.очкиШахты = тег.getInt("очкиШахты");
        this.уровеньШахты = тег.getInt("уровеньШахты");
        this.опытШахты = тег.getInt("опытШахты");
        this.стенкиШахтыПоказаны = тег.contains("стенкиШахтыПоказаны") ? WorldSkills.числа(тег, "стенкиШахтыПоказаны") : null;
        this.узлыШахтыПоказаны = тег.contains("узлыШахтыПоказаны") ? WorldSkills.строки(тег, "узлыШахтыПоказаны") : null;
        this.ступеньШахтыПоказана = тег.contains("ступеньШахтыПоказана") ? Integer.valueOf(тег.getInt("ступеньШахтыПоказана")) : null;
        this.киркаШахтыПоказана = тег.getBoolean("киркаШахтыПоказана");
        this.вместеВШахте = тег.getLong("вместеВШахте");
        this.рудыУчёбы = тег.contains("рудыУчёбы") ? WorldSkills.строки(тег, "рудыУчёбы") : List.of();
        this.первыйУголь = тег.getBoolean("первыйУголь");
        this.первоеЖелезо = тег.getBoolean("первоеЖелезо");
        this.первыйЛазурит = тег.getBoolean("первыйЛазурит");
        this.первыеРуды = тег.contains("первыеРуды") ? WorldSkills.строки(тег, "первыеРуды") : List.of();
        this.первоеКопаниеЖдёт = тег.getBoolean("первоеКопаниеЖдёт");
        this.ступеньСада = Math.max(0, тег.getInt("ступеньСада"));
        this.ступеньСтада = Math.max(0, тег.getInt("ступеньСтада"));
        this.ступеньДружбы = Math.max(0, тег.getInt("ступеньДружбы"));
        this.ступеньСтройки = Math.max(0, тег.getInt("ступеньСтройки"));
        this.очкиСтройки = Math.max(0, тег.getInt("очкиСтройки"));
        this.очкиСада = Math.max(0, тег.getInt("очкиСада"));
        this.очкиСтада = Math.max(0, тег.getInt("очкиСтада"));
        this.очкиДружбы = Math.max(0, тег.getInt("очкиДружбы"));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public NbtCompound writeNbt(NbtCompound nbt) {
        this.тело(nbt);
        if (!this.профили.isEmpty()) {
            NbtCompound все = new NbtCompound();
            WorldSkills worldSkills = this;
            synchronized (worldSkills) {
                for (Map.Entry<UUID, WorldSkills> пара : this.профили.entrySet()) {
                    NbtCompound под = new NbtCompound();
                    пара.getValue().тело(под);
                    все.put(пара.getKey().toString(), (NbtElement)под);
                }
            }
            nbt.put("профили", (NbtElement)все);
        }
        return nbt;
    }

    private void тело(NbtCompound nbt) {
        NbtList открытые = new NbtList();
        this.открытые.forEach(s -> открытые.add(NbtString.of((String)s)));
        nbt.put("открытые", (NbtElement)открытые);
        nbt.putInt("очкиБоя", this.очкиБоя);
        nbt.putInt("уровеньБоя", this.уровеньБоя);
        nbt.putInt("опытБоя", this.опытБоя);
        if (this.стенкиПоказаны != null) {
            NbtList стенки = new NbtList();
            this.стенкиПоказаны.forEach(i -> стенки.add(NbtInt.of((int)i)));
            nbt.put("стенкиПоказаны", (NbtElement)стенки);
        }
        if (this.узлыПоказаны != null) {
            NbtList узлы = new NbtList();
            this.узлыПоказаны.forEach(s -> узлы.add(NbtString.of((String)s)));
            nbt.put("узлыПоказаны", (NbtElement)узлы);
        }
        if (this.ступеньБояПоказана != null) {
            nbt.putInt("ступеньБояПоказана", this.ступеньБояПоказана.intValue());
        }
        nbt.putBoolean("замокБояСломан", this.замокБояСломан);
        nbt.putLong("прожито", this.прожито);
        nbt.putLong("часыБыли", this.часыБыли);
        nbt.putInt("очкиБориВзято", this.очкиБориВзято);
        nbt.putInt("очкиБориПоказано", this.очкиБориПоказано);
        if (this.ступеньБориПоказана != null) {
            nbt.putInt("ступеньБориПоказана", this.ступеньБориПоказана.intValue());
        }
        nbt.putInt("очкиШахты", this.очкиШахты);
        nbt.putInt("уровеньШахты", this.уровеньШахты);
        nbt.putInt("опытШахты", this.опытШахты);
        if (this.стенкиШахтыПоказаны != null) {
            NbtList стенкиШахты = new NbtList();
            this.стенкиШахтыПоказаны.forEach(i -> стенкиШахты.add(NbtInt.of((int)i)));
            nbt.put("стенкиШахтыПоказаны", (NbtElement)стенкиШахты);
        }
        if (this.узлыШахтыПоказаны != null) {
            NbtList узлыШахты = new NbtList();
            this.узлыШахтыПоказаны.forEach(s -> узлыШахты.add(NbtString.of((String)s)));
            nbt.put("узлыШахтыПоказаны", (NbtElement)узлыШахты);
        }
        if (this.ступеньШахтыПоказана != null) {
            nbt.putInt("ступеньШахтыПоказана", this.ступеньШахтыПоказана.intValue());
        }
        nbt.putBoolean("киркаШахтыПоказана", this.киркаШахтыПоказана);
        nbt.putLong("вместеВШахте", this.вместеВШахте);
        NbtList руды = new NbtList();
        this.рудыУчёбы.forEach(s -> руды.add(NbtString.of((String)s)));
        nbt.put("рудыУчёбы", (NbtElement)руды);
        nbt.putBoolean("первыйУголь", this.первыйУголь);
        nbt.putBoolean("первоеЖелезо", this.первоеЖелезо);
        nbt.putBoolean("первыйЛазурит", this.первыйЛазурит);
        NbtList первые = new NbtList();
        this.первыеРуды.forEach(s -> первые.add(NbtString.of((String)s)));
        nbt.put("первыеРуды", (NbtElement)первые);
        nbt.putBoolean("первоеКопаниеЖдёт", this.первоеКопаниеЖдёт);
        nbt.putInt("ступеньСада", this.ступеньСада);
        nbt.putInt("ступеньСтада", this.ступеньСтада);
        nbt.putInt("ступеньДружбы", this.ступеньДружбы);
        nbt.putInt("ступеньСтройки", this.ступеньСтройки);
        nbt.putInt("очкиСтройки", this.очкиСтройки);
        nbt.putInt("очкиСада", this.очкиСада);
        nbt.putInt("очкиСтада", this.очкиСтада);
        nbt.putInt("очкиДружбы", this.очкиДружбы);
    }

    private static List<String> строки(NbtCompound тег, String ключ) {
        ArrayList<String> с = new ArrayList<String>();
        NbtList список = тег.getList(ключ, 8);
        for (int i = 0; i < список.size(); ++i) {
            с.add(список.getString(i));
        }
        return List.copyOf(с);
    }

    private static List<Integer> числа(NbtCompound тег, String ключ) {
        ArrayList<Integer> с = new ArrayList<Integer>();
        NbtList список = тег.getList(ключ, 3);
        for (int i = 0; i < список.size(); ++i) {
            с.add(список.getInt(i));
        }
        return List.copyOf(с);
    }

    static {
        сейчас = КОРЕНЬ = new WorldSkills();
        ВЫБРАН = new ThreadLocal();
        СТЕК = ThreadLocal.withInitial(ArrayDeque::new);
        ЗЕРКАЛО = new WorldSkills();
    }
}

