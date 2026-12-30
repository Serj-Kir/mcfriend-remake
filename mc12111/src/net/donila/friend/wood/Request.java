/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.wood;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class Request {
    public UUID чей;
    public BlockPos откуда;
    public int сколько;
    public int нарублено;
    public Шаг шаг = Шаг.ТОПОР;
    public BlockPos дерево;
    public final LongArrayList брёвнаДерева = new LongArrayList();
    public boolean деревоГигант;
    public boolean деревоТвоё;
    public boolean можноТвоё;
    public boolean руками;
    public boolean просилТопор;
    public long ждётДо = -1L;
    public boolean заМной;
    public boolean далеко;
    public String бросил = "";
    public final LongOpenHashSet нельзя = new LongOpenHashSet();
    public final List<BlockPos> столб = new ArrayList<BlockPos>();
    public final List<BlockPos> мост = new ArrayList<BlockPos>();
    public final List<BlockPos> ямки = new ArrayList<BlockPos>();
    public BlockPos сундук;
    public int вСундуке;
    public boolean ужеГоворил;
    public int выбрано;
    public String вопрос = "";
    public String ответ = "";
    public boolean помощь;
    public boolean взялсяРядом;
    public boolean далекоСказал;
    public boolean ушёл;
    public boolean убежал;
    public boolean другаяСказал;
    public boolean спал;
    public long ждуСпускаДо = -1L;
    public boolean ждалСпуска;
    public long неРаньше = -1L;
    public boolean столбКТебе;
    public boolean мимоТебя;
    public boolean себе;
    public int кубик;
    public static final int ПРОСИТ = 1;
    public static final int САМ = 2;
    public boolean делаетТопор;
    public int тебе = -1;
    public int себеНадо;
    public int своих;
    public int своихПалок;
    public boolean сменилась;
    public int переменБыло = -1;
    public Vec3d идуОткуда;
    public static final String ТОПОР = "топор";
    public static final String ТВОЁ = "твоё";
    public static final String СУНДУК = "сундук";
    public static final String РУКАМИ = "руками";
    public static final String МОЖНО = "можно";
    public static final String НЕЛЬЗЯ = "нельзя";
    public static final String ОТДАЙ = "отдай";
    public static final String ПУСТЬ = "пусть";

    public Request(UUID чей, BlockPos откуда) {
        this.чей = чей;
        this.откуда = откуда.toImmutable();
    }

    public boolean идёт() {
        return this.шаг != Шаг.ДОЛОЖИТЬ && this.шаг != Шаг.ПРИ_ВСТРЕЧЕ && this.шаг != Шаг.МЕСТО;
    }

    public NbtCompound save() {
        NbtCompound t = new NbtCompound();
        net.donila.friend.compat.NbtCompat.putUuid(t, "who", this.чей);
        t.putLong("from", this.откуда.asLong());
        t.putInt("want", this.сколько);
        t.putInt("have", this.нарублено);
        t.putString("step", this.шаг.name());
        if (this.дерево != null) {
            t.putLong("tree", this.дерево.asLong());
        }
        t.putBoolean("yours", this.можноТвоё);
        t.putBoolean("hands", this.руками);
        t.putBoolean("asked", this.просилТопор);
        t.putLong("until", this.ждётДо);
        t.putBoolean("follow", this.заМной);
        t.putBoolean("far", this.далеко);
        t.putString("quit", this.бросил);
        t.put("no", (NbtElement)new NbtLongArray(this.нельзя.toLongArray()));
        t.put("pillar", (NbtElement)new NbtLongArray(this.столб.stream().mapToLong(BlockPos::asLong).toArray()));
        t.put("bridge", (NbtElement)new NbtLongArray(this.мост.stream().mapToLong(BlockPos::asLong).toArray()));
        t.put("holes", (NbtElement)new NbtLongArray(this.ямки.stream().mapToLong(BlockPos::asLong).toArray()));
        if (this.сундук != null) {
            t.putLong("chest", this.сундук.asLong());
            t.putInt("inChest", this.вСундуке);
        }
        t.putBoolean("already", this.ужеГоворил);
        t.putInt("chosen", this.выбрано);
        t.putString("question", this.вопрос);
        t.putString("answer", this.ответ);
        t.putBoolean("slept", this.спал);
        t.putBoolean("help", this.помощь);
        t.put("treeLogs", (NbtElement)new NbtLongArray(this.брёвнаДерева.toLongArray()));
        t.putBoolean("treeGiant", this.деревоГигант);
        t.putBoolean("treeYours", this.деревоТвоё);
        t.putBoolean("helpStarted", this.взялсяРядом);
        t.putBoolean("helpFarSaid", this.далекоСказал);
        t.putBoolean("helpYouLeft", this.ушёл);
        t.putBoolean("helpYouRan", this.убежал);
        t.putLong("waitDown", this.ждуСпускаДо);
        t.putBoolean("waitedDown", this.ждалСпуска);
        t.putLong("notBefore", this.неРаньше);
        t.putBoolean("pillarToYou", this.столбКТебе);
        t.putBoolean("pastYou", this.мимоТебя);
        t.putBoolean("self", this.себе);
        t.putInt("die", this.кубик);
        t.putBoolean("makeAxe", this.делаетТопор);
        t.putInt("yourShare", this.тебе);
        t.putInt("selfNeed", this.себеНадо);
        t.putInt("ownLogs", this.своих);
        t.putInt("ownSticks", this.своихПалок);
        return t;
    }

    public static Request load(NbtCompound t) {
        Request р = new Request(net.donila.friend.compat.NbtCompat.getUuid(t, "who"), BlockPos.fromLong((long)t.getLong("from", 0L)));
        р.сколько = t.getInt("want", 0);
        р.нарублено = t.getInt("have", 0);
        try {
            р.шаг = Шаг.valueOf(t.getString("step", ""));
        }
        catch (IllegalArgumentException беда) {
            р.шаг = Шаг.ИСКАТЬ;
        }
        р.дерево = t.contains("tree") ? BlockPos.fromLong((long)t.getLong("tree", 0L)) : null;
        р.можноТвоё = t.getBoolean("yours", false);
        р.руками = t.getBoolean("hands", false);
        р.просилТопор = t.getBoolean("asked", false);
        р.ждётДо = t.getLong("until", 0L);
        р.заМной = t.getBoolean("follow", false);
        р.далеко = t.getBoolean("far", false);
        р.бросил = t.getString("quit", "");
        for (long к : t.getLongArray("no").orElse(new long[0])) {
            р.нельзя.add(к);
        }
        for (long к : t.getLongArray("bridge").orElse(new long[0])) {
            р.мост.add(BlockPos.fromLong((long)к));
        }
        for (long к : t.getLongArray("pillar").orElse(new long[0])) {
            р.столб.add(BlockPos.fromLong((long)к));
        }
        for (long к : t.getLongArray("holes").orElse(new long[0])) {
            р.ямки.add(BlockPos.fromLong((long)к));
        }
        if (t.contains("chest")) {
            р.сундук = BlockPos.fromLong((long)t.getLong("chest", 0L));
            р.вСундуке = t.getInt("inChest", 0);
        }
        р.ужеГоворил = t.getBoolean("already", false);
        р.выбрано = t.getInt("chosen", 0);
        р.вопрос = t.getString("question", "");
        р.ответ = t.getString("answer", "");
        р.спал = t.getBoolean("slept", false);
        р.помощь = t.getBoolean("help", false);
        for (long к : t.getLongArray("treeLogs").orElse(new long[0])) {
            р.брёвнаДерева.add(к);
        }
        р.деревоГигант = t.getBoolean("treeGiant", false);
        р.деревоТвоё = t.getBoolean("treeYours", false);
        р.взялсяРядом = t.getBoolean("helpStarted", false);
        р.далекоСказал = t.getBoolean("helpFarSaid", false);
        р.ушёл = t.getBoolean("helpYouLeft", false);
        р.убежал = t.getBoolean("helpYouRan", false);
        р.ждуСпускаДо = t.contains("waitDown") ? t.getLong("waitDown", 0L) : -1L;
        р.ждалСпуска = t.getBoolean("waitedDown", false);
        р.неРаньше = t.contains("notBefore") ? t.getLong("notBefore", 0L) : -1L;
        р.столбКТебе = t.getBoolean("pillarToYou", false);
        р.мимоТебя = t.getBoolean("pastYou", false);
        р.себе = t.getBoolean("self", false);
        р.кубик = t.getInt("die", 0);
        р.делаетТопор = t.getBoolean("makeAxe", false);
        р.тебе = t.contains("yourShare") ? t.getInt("yourShare", 0) : -1;
        р.себеНадо = t.getInt("selfNeed", 0);
        р.своих = t.getInt("ownLogs", 0);
        р.своихПалок = t.getInt("ownSticks", 0);
        return р;
    }

    public static enum Шаг {
        ТОПОР,
        ИСКАТЬ,
        СПРОСИТЬ,
        ИДТИ,
        РУБИТЬ,
        СПУСК,
        ОТДАТЬ,
        СУНДУК,
        ПРЯТАТЬСЯ,
        ДОЛОЖИТЬ,
        ПРИ_ВСТРЕЧЕ,
        МЕСТО,
        ЖДАТЬ,
        КРАФТ;

    }
}

