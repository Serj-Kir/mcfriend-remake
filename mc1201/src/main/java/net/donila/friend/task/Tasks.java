/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Follow;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Task;
import net.donila.friend.task.TaskRegistry;
import net.donila.friend.task.Блоки;
import net.donila.friend.task.УВхода;

public final class Tasks {
    private static final int BROKEN_TICKS = 40;
    private final List<Task> all;
    private Task current;
    private Task вытесняет;
    private int broken;

    private Tasks(List<Task> tasks) {
        this.all = new ArrayList<Task>(tasks);
        this.all.sort(Comparator.comparingInt(Task::rank).reversed());
    }

    public static Tasks forBorya() {
        return new Tasks(TaskRegistry.all());
    }

    public boolean безДела() {
        return this.current == null || this.current instanceof Follow || this.current instanceof NothingToDo || this.current instanceof HomeIdle || this.current instanceof УВхода || this.current instanceof Блоки;
    }

    public boolean стоитЗаТобой(BoryaEntity who) {
        Follow за;
        Task task = this.current;
        return task instanceof Follow && (за = (Follow)task).стоитРядом(who);
    }

    public boolean ведётВТоннеле(BoryaEntity who) {
        Follow за;
        Task task = this.current;
        return task instanceof Follow && (за = (Follow)task).ведётВТоннеле(who);
    }

    public boolean заТобой() {
        return this.current instanceof Follow;
    }

    public Task current() {
        return this.current;
    }

    public Task вытесняет() {
        return this.вытесняет;
    }

    public String откуда() {
        if (this.current == null) {
            return null;
        }
        String где = this.current.откуда();
        return где != null ? где : this.current.getClass().getSimpleName() + ".claims";
    }

    public String now() {
        if (this.current == null) {
            return "—";
        }
        String doing = this.current.doing();
        return doing.isEmpty() ? this.current.name() : this.current.name() + " · " + doing;
    }

    public void tick(BoryaEntity who) {
        if (this.broken > 0) {
            --this.broken;
            return;
        }
        try {
            this.step(who);
        }
        catch (RuntimeException fault) {
            this.fault(who, fault);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void step(BoryaEntity who) {
        if (who.ordered()) {
            this.drop(who, "приказ человека", true);
            return;
        }
        if (who.fleeing()) {
            this.drop(who, "жар — отходит", true);
            return;
        }
        if (who.выбирается()) {
            this.drop(who, "застрял — выбирается", true);
            return;
        }
        Task ended = null;
        if (this.current != null && this.current.done(who)) {
            ended = this.current;
            this.drop(who, "кончилось само", false);
            who.освободился();
        }
        for (Task task : this.all) {
            if (this.current != null && task.rank() <= this.current.rank()) break;
            if (task == ended || task.rank() < 30 && who.age % 10 != 0 || !task.claims(who)) continue;
            if (this.current != null && this.current.держит(who) && task.rank() < 60) break;
            this.вытесняет = task;
            try {
                this.drop(who, "важнее «" + task.name() + "»", true);
            }
            finally {
                this.вытесняет = null;
            }
            this.current = task;
            McFriend.LOGGER.info("Боря: взялся за «{}»", task.name());
            task.begin(who);
            break;
        }
        if (this.current != null) {
            this.current.tick(who);
        }
    }

    public void прервать(BoryaEntity who, String why) {
        try {
            this.drop(who, why, true);
        }
        catch (RuntimeException fault) {
            this.fault(who, fault);
        }
    }

    private void drop(BoryaEntity who, String why, boolean прервали) {
        if (this.current == null) {
            return;
        }
        Task was = this.current;
        this.current = null;
        McFriend.LOGGER.info("Боря: бросил «{}» — {}", was.name(), why);
        if (!(!прервали || was instanceof Foe && this.вытесняет instanceof Fight)) {
            who.bubble().оборвать(was);
        }
        was.end(who);
    }

    private void fault(BoryaEntity who, RuntimeException fault) {
        Task was = this.current;
        this.current = null;
        this.broken = 40;
        McFriend.LOGGER.error("Боря: ДЕЛО УПАЛО{} — дела стоят {} с", new Object[]{was == null ? "" : " в «" + was.name() + "»", 2, fault});
        if (was == null) {
            return;
        }
        who.bubble().оборвать(was);
        try {
            was.end(who);
        }
        catch (RuntimeException again) {
            McFriend.LOGGER.error("Боря: и убрать за делом не вышло", (Throwable)again);
        }
    }
}

