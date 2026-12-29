/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Objects;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Task;
import net.donila.friend.task.Watched;
import net.donila.friend.task.КБлоку;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class SneakGreeting {
    private static final double RANGE = 6.0;
    private static final int TAPS = 3;
    private static final int WINDOW = 40;
    private static final int MAX_PRESS = 12;
    private static final int COOLDOWN = 120;
    private static final int PULSE = 5;
    private static final int DURATION = 30;
    private UUID player;
    private int taps;
    private int window;
    private int downTicks;
    private int elapsed = 30;
    private int cooldown;
    private boolean previousSneak;
    private boolean ownsPose;

    public void tick(BoryaEntity who) {
        PlayerEntity target;
        UUID id;
        if (who.getWorld().isClient()) {
            return;
        }
        if (this.cooldown > 0) {
            --this.cooldown;
        }
        UUID uUID = id = (target = who.свойРядом(6.0)) == null ? null : target.getUuid();
        if (!Objects.equals(this.player, id)) {
            this.stop(who);
            this.player = id;
            this.clearGesture();
            this.previousSneak = false;
        }
        boolean sneaking = target != null && target.isSneaking();
        boolean wasSneaking = this.previousSneak;
        this.previousSneak = sneaking;
        if (this.window > 0 && --this.window == 0) {
            this.clearGesture();
        }
        if (this.elapsed < 30) {
            this.clearGesture();
            if (target == null || !SneakGreeting.safe(who) || who.getPose() != EntityPose.STANDING && (!this.ownsPose || who.getPose() != EntityPose.CROUCHING)) {
                this.stop(who);
                return;
            }
            ++this.elapsed;
            if (this.elapsed >= 30) {
                this.stop(who);
                return;
            }
            this.pose(who, this.elapsed / 5 % 2 == 0);
            return;
        }
        if (target == null || this.cooldown > 0 || !SneakGreeting.safe(who) || who.getPose() != EntityPose.STANDING || who.bubble().говорит() || !Watched.смотритНа(target, who) || !SneakGreeting.seesPlayer(who, target)) {
            this.clearGesture();
            return;
        }
        if (sneaking) {
            if (!wasSneaking) {
                if (this.window == 0) {
                    this.window = 40;
                    this.taps = 0;
                }
                this.downTicks = 1;
            } else if (this.downTicks > 0 && ++this.downTicks > 12) {
                this.clearGesture();
            }
            return;
        }
        if (!wasSneaking || this.downTicks == 0 || this.window == 0) {
            return;
        }
        this.downTicks = 0;
        if (++this.taps < 3) {
            return;
        }
        this.clearGesture();
        if (!Remark.сказать(who, Lines.SHIFT_HELLO, this)) {
            this.cooldown = 10;
            return;
        }
        this.cooldown = 120;
        this.elapsed = 0;
        this.pose(who, true);
    }

    private void clearGesture() {
        this.downTicks = 0;
        this.window = 0;
        this.taps = 0;
    }

    private static boolean seesPlayer(BoryaEntity who, PlayerEntity target) {
        Vec3d direction = target.getEyePos().subtract(who.getEyePos()).normalize();
        Vec3d head = Vec3d.fromPolar((float)who.getPitch(), (float)who.getHeadYaw());
        return head.dotProduct(direction) >= 0.5 && Sights.видно((Entity)who, (Entity)target);
    }

    static boolean safe(BoryaEntity who) {
        Task current = who.tasks().current();
        boolean idle = current == null || current.getClass() == NothingToDo.class || current instanceof HomeIdle || current instanceof КБлоку || who.tasks().стоитЗаТобой(who);
        return idle && who.isAlive() && !who.isRemoved() && who.isOnGround() && who.getVelocity().horizontalLengthSquared() < 0.0025 && !who.isSleeping() && !who.вОбмороке() && !who.ordered() && !who.fleeing() && !who.выбирается() && !who.дерётсяСейчас() && !who.злится() && !who.враги().настороже() && !who.isTouchingWater() && !who.isClimbing() && !who.isUsingItem() && !who.isOnFire() && !who.isInLava();
    }

    private void pose(BoryaEntity who, boolean crouch) {
        if (crouch) {
            if (who.getPose() == EntityPose.STANDING) {
                who.setPose(EntityPose.CROUCHING);
                this.ownsPose = true;
            }
        } else if (this.ownsPose) {
            if (who.getPose() == EntityPose.CROUCHING) {
                who.setPose(EntityPose.STANDING);
            }
            this.ownsPose = false;
        }
    }

    private void stop(BoryaEntity who) {
        this.pose(who, false);
        this.elapsed = 30;
    }

    public void reset(BoryaEntity who) {
        this.stop(who);
        this.player = null;
        this.clearGesture();
        this.cooldown = 0;
        this.previousSneak = false;
    }
}

