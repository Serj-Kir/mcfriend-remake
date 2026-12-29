/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fallen;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class Оффлайн
implements Task {
    static final int RANK = 1;
    private BlockPos центр;
    private int начал;
    private boolean сказал;
    private double прошлыйX;
    private double прошлыйZ;
    private double путьЗаОкно;

    @Override
    public String name() {
        return "занимается собой";
    }

    @Override
    public int rank() {
        return 1;
    }

    private static boolean игрокРядом(BoryaEntity who) {
        World world = who.getWorld();
        for (PlayerEntity p : world.getPlayers()) {
            if (p.isSpectator() || !p.isAlive() || !(p.squaredDistanceTo((Entity)who) <= 4096.0)) continue;
            return true;
        }
        return false;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.isSleeping() || who.вОбмороке() || who.ordered() || who.switched("ходить за мной") || Оффлайн.игрокРядом(who)) {
            return false;
        }
        Task дело = who.tasks().current();
        if (дело instanceof Fight || дело instanceof Foe || дело instanceof Faint || дело instanceof Fallen) {
            return false;
        }
        return who.getWorld() instanceof ServerWorld;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.начал = who.age;
        this.сказал = false;
        this.прошлыйX = who.getX();
        this.прошлыйZ = who.getZ();
        this.путьЗаОкно = 0.0;
        this.центр = who.дом().дом() != null ? BlockPos.ofFloored((double)who.дом().дом().x(), (double)who.дом().дом().низ(), (double)who.дом().дом().z()) : who.getBlockPos();
    }

    @Override
    public void tick(BoryaEntity who) {
        double шаг;
        if (!this.сказал) {
            this.сказал = Remark.сказать(who, Lines.ОФФЛАЙН, this);
        }
        if ((шаг = Math.hypot(who.getX() - this.прошлыйX, who.getZ() - this.прошлыйZ)) < 2.0) {
            this.путьЗаОкно += шаг;
        }
        this.прошлыйX = who.getX();
        this.прошлыйZ = who.getZ();
        if (who.age % 100 == 0) {
            int x = this.центр.getX() + who.getRandom().nextInt(17) - 8;
            int z = this.центр.getZ() + who.getRandom().nextInt(17) - 8;
            BlockPos куда = Spots.ground((BlockView)who.getWorld(), x, z, this.центр.getY(), 8, 8, who.getHeight());
            if (куда == null) {
                McFriend.LOGGER.info("Боря: оффлайн — в колонке {},{} нет места, точку пропускаю", x, z);
            } else if (!who.WalkTo(куда)) {
                McFriend.LOGGER.info("Боря: оффлайн — до {} не дойти, топчусь", куда.toShortString());
            }
        }
        if (who.age % 200 == 0) {
            if (this.путьЗаОкно >= 8.0) {
                FightProgress.добавитьОпыт(1);
                MineProgress.добавитьОпыт(1);
                McFriend.LOGGER.info("Боря: тренируется без тебя — прошёл {} бл, очки копятся", String.format(Locale.ROOT, "%.1f", this.путьЗаОкно));
            }
            this.путьЗаОкно = 0.0;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return Оффлайн.игрокРядом(who) || who.age - this.начал > 1200 || who.isSleeping() || who.вОбмороке();
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
    }
}

