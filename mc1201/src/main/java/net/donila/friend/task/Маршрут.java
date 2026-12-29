/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Route;
import net.donila.friend.move.Router;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fallen;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Follow;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Блоки;
import net.donila.friend.task.Оффлайн;
import net.donila.friend.task.УВхода;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;

public final class Маршрут
implements Task {
    static final int RANK = 12;
    private static final double БЮДЖЕТ_МС = 2.0;
    private static final int ПЕРЕСЧЁТ_ТИКОВ = 600;
    private static final int ПРЕДЕЛ_УЗЛОВ = 4000;
    private static final int СДВИГ_ЦЕЛИ = 24;
    private Route путь = Route.NONE;
    private Router.Search поиск;
    private BlockPos цельПоиска;
    private BlockPos цель;
    private int trip = -1;
    private long идтиДо = -1L;
    private int пересчёт;
    private int конец;
    private int безДороги;
    private int пыталсяТелепорт = -1073741824;

    @Override
    public String name() {
        return "строит маршрут";
    }

    @Override
    public int rank() {
        return 12;
    }

    private static PlayerEntity хозяин(BoryaEntity who) {
        if (who.хозяин() == null) {
            return null;
        }
        return who.getWorld().getPlayerByUuid(who.хозяин());
    }

    @Override
    public boolean claims(BoryaEntity who) {
        PlayerEntity далёкий;
        if (who.isSleeping() || who.вОбмороке() || who.ordered() || !(who.getWorld() instanceof ServerWorld)) {
            return false;
        }
        Task дело = who.tasks().current();
        if (дело instanceof Fight || дело instanceof Foe || дело instanceof Faint || дело instanceof Fallen || дело instanceof Sleep) {
            return false;
        }
        boolean зовёт = who.switched("ходить за мной");
        if (!(зовёт || дело == null || дело instanceof NothingToDo || дело instanceof Follow || дело instanceof HomeIdle || дело instanceof УВхода || дело instanceof Блоки || дело instanceof Оффлайн || (далёкий = Маршрут.хозяин(who)) != null && !(далёкий.squaredDistanceTo((Entity)who) <= 65536.0))) {
            return false;
        }
        if (who.свояШахта().вПоходе()) {
            return false;
        }
        PlayerEntity хозяин = Маршрут.хозяин(who);
        return хозяин != null && !хозяин.isSpectator() && хозяин.squaredDistanceTo((Entity)who) > 2304.0;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.пересчёт = 0;
        this.конец = who.age + 2400;
        this.путь = Route.NONE;
        this.поиск = null;
        this.цельПоиска = null;
        this.цель = null;
        this.trip = -1;
        this.идтиДо = -1L;
        this.безДороги = 0;
        this.пыталсяТелепорт = -1073741824;
        who.stop();
        who.вплавь(true);
    }

    private void начатьПоиск(BoryaEntity who, PlayerEntity хозяин) {
        this.поиск = Router.begin((BlockView)who.getWorld(), who.getBlockPos(), хозяин.getBlockPos(), who.body()).cap(4000);
        this.цельПоиска = хозяин.getBlockPos().toImmutable();
        this.пересчёт = who.age + 600;
    }

    private void шагПоиска(BoryaEntity who) {
        if (this.поиск == null) {
            return;
        }
        this.поиск.think(2.0);
        if (!this.поиск.done()) {
            return;
        }
        this.путь = this.поиск.visited() > 0 ? this.поиск.route() : Route.NONE;
        this.пересчёт = who.age + (this.путь.isEmpty() ? 100 : 600);
        McFriend.LOGGER.info("Боря: маршрут к тебе — {} шагов, {}", (Object)this.путь.size(), (this.путь.reached() ? "дошёл" : "ищу обход"));
        this.поиск = null;
    }

    @Override
    public void tick(BoryaEntity who) {
        List<BlockPos> точки;
        BlockPos новаяЦель;
        this.шагПоиска(who);
        PlayerEntity хозяин = Маршрут.хозяин(who);
        if (хозяин == null) {
            return;
        }
        who.вплавь(true);
        who.вплавьДо(who.getWorld().getTime() + 40L);
        if (this.поиск == null && this.путь.isEmpty()) {
            if (this.безДороги == 0) {
                this.безДороги = who.age;
            } else if (who.age - this.безДороги > 600 && who.age - this.пыталсяТелепорт >= 600 && who.squaredDistanceTo((Entity)хозяин) > 256.0) {
                this.пыталсяТелепорт = who.age;
                if (Teleport.кТебеНетДороги(who, хозяин, "маршрута нет")) {
                    this.безДороги = 0;
                    return;
                }
            }
        } else {
            this.безДороги = 0;
        }
        if (this.поиск == null && who.age >= this.пересчёт && (this.цельПоиска == null || this.цельПоиска.getSquaredDistance((Vec3i)хозяин.getBlockPos()) > 576.0)) {
            this.начатьПоиск(who, хозяин);
        }
        BlockPos blockPos = новаяЦель = (точки = this.путь.positions()).isEmpty() ? хозяин.getBlockPos() : точки.get(Math.min(3, точки.size() - 1));
        if (this.цель == null || this.цель.getSquaredDistance((Vec3i)новаяЦель) >= 9.0 || who.trip() != this.trip || (long)who.age > this.идтиДо) {
            who.WalkTo(новаяЦель);
            this.trip = who.trip();
            this.цель = новаяЦель.toImmutable();
            this.идтиДо = (long)who.age + 200L;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        PlayerEntity хозяин = Маршрут.хозяин(who);
        return who.age >= this.конец || хозяин == null || хозяин.squaredDistanceTo((Entity)who) <= 1024.0 || who.isSleeping() || who.вОбмороке();
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
        this.поиск = null;
        who.вплавь(false);
        McFriend.LOGGER.info("Боря: переход по маршруту завершён, шагов {}", (Object)this.путь.size());
    }
}

