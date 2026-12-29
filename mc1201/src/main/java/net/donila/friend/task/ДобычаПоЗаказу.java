/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.compat.Compat;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Breaking;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Добывает;
import net.donila.friend.task.ЗаказДобычи;
import net.donila.friend.task.ПодЗемлёй;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class ДобычаПоЗаказу
implements Task {
    private static final int РАДИУС = 32;
    private static final int ГЛУБИНА = 32;
    private static final int СКАНИРОВАНИЕ_ЗА_ТИК = 1500;
    private static final long ПРЕДЕЛ_БЕЗ_ДОБЫЧИ = 3600L;
    private static final long БЕЗ_ПРОДВИЖЕНИЯ = 200L;
    private static final long ЖДАТЬ_ДОРОГИ = 600L;
    private static final double ДОТЯНУТЬСЯ = 20.25;
    private Iterator<BlockPos> сканер;
    private BlockPos центрСкана;
    private final List<BlockPos> цели = new ArrayList<BlockPos>();
    private long следующая = -1L;
    private long идтиДо = -1L;
    private long дойтиДо = -1L;
    private BlockPos цельПлан;
    private int trip = -1;
    private BlockPos бью;
    private double сделано;
    private int взмах;
    private long последнийДобыт;
    private double ближе = Double.MAX_VALUE;
    private long ближеС;
    private int нечем;
    private boolean сказалЦель;
    private Block отдаюБлок;
    private int отдаюСколько;
    private final Set<BlockPos> дерево = new HashSet<BlockPos>();
    private static final int БРЁВЕН_В_ДЕРЕВЕ = 96;
    private final List<BlockPos> столб = new ArrayList<BlockPos>();
    private BlockPos ставлюНа;
    private long ставлюДо;
    private double разбираю;
    private long слезаюС = -1L;
    private static final double ПРЫЖОК_ДОСТАЁТ = 6.0;
    private static final int СТОЛБ_НЕ_ВЫШЕ = 24;

    @Override
    public String name() {
        return "добывает по заказу";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.заказДобычи().активен() && who.getWorld() instanceof ServerWorld && !who.isSleeping() && !who.вОбмороке() && !who.ordered();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.отдаюБлок = ДобычаПоЗаказу.блок(who.заказДобычи().блок());
        this.отдаюСколько = who.заказДобычи().надо();
        this.начатьПоиск(who);
        this.цели.clear();
        this.дерево.clear();
        this.столб.clear();
        this.ставлюНа = null;
        this.разбираю = 0.0;
        this.слезаюС = -1L;
        this.цельПлан = null;
        this.дойтиДо = -1L;
        this.trip = -1;
        this.бью = null;
        this.сделано = 0.0;
        this.взмах = 0;
        this.следующая = -1L;
        this.нечем = 0;
        this.сказалЦель = false;
        this.ближе = Double.MAX_VALUE;
        this.ближеС = this.последнийДобыт = who.getWorld().getTime();
        McFriend.LOGGER.info("Боря: заказ — {} × {}, ищу рядом", who.заказДобычи().блок(), (Object)this.отдаюСколько);
    }

    @Override
    public void end(BoryaEntity who) {
        ServerWorld мир;
        World world = who.getWorld();
        if (world instanceof ServerWorld) {
            мир = (ServerWorld)world;
            if (this.бью != null) {
                мир.setBlockBreakingInfo(who.getId(), this.бью, -1);
            }
        }
        if ((world = who.getWorld()) instanceof ServerWorld) {
            мир = (ServerWorld)world;
            if (!this.столб.isEmpty()) {
                for (int i = this.столб.size() - 1; i >= 0; --i) {
                    this.разобрать(who, мир, this.столб.get(i));
                }
                this.столб.clear();
            }
        }
        if (!who.заказДобычи().активен()) {
            this.отдатьДобытое(who);
        }
        this.бью = null;
        who.stop();
        this.цельПлан = null;
        this.дойтиДо = -1L;
        this.trip = -1;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return !who.заказДобычи().активен() && this.столб.isEmpty();
    }

    @Override
    public boolean держит(BoryaEntity who) {
        return !this.столб.isEmpty();
    }

    @Override
    public void tick(BoryaEntity who) {
        ItemStack инструмент;
        BlockPos цель;
        ЗаказДобычи заказ = who.заказДобычи();
        World world = who.getWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld мир = (ServerWorld)world;
        if (!(this.столб.isEmpty() || заказ.активен() && !this.дерево.isEmpty())) {
            this.слезать(who, мир);
            return;
        }
        if (!заказ.активен()) {
            return;
        }
        long сейчас = мир.getTime();
        if (сейчас - this.последнийДобыт > 3600L) {
            Remark.сказать(who, Lines.ЗАКАЗ_НЕТ, null);
            заказ.сбросить();
            return;
        }
        Block нужный = ДобычаПоЗаказу.блок(заказ.блок());
        if (нужный == null || нужный == Blocks.AIR) {
            Remark.сказать(who, Lines.ЗАКАЗ_НЕ_ЗНАЮ, null);
            заказ.сбросить();
            return;
        }
        if (this.цели.isEmpty()) {
            if (сейчас < this.следующая) {
                return;
            }
            this.следующая = сейчас + 4L;
            this.искать(who, мир, нужный);
            if (this.цели.isEmpty()) {
                if (this.сканер == null || !this.сканер.hasNext()) {
                    McFriend.LOGGER.info("Боря: заказ — {} рядом не нашёл, сдаюсь", заказ.блок());
                    Remark.сказать(who, Lines.ЗАКАЗ_НЕТ, null);
                    заказ.сбросить();
                }
                return;
            }
        }
        if (Compat.smartNpcОхраняемыйБлок((World)мир, цель = this.цели.get(0))) {
            Compat.smartNpcНельзя(who, цель);
            this.убратьЦель(who);
            this.сброситьУдар();
            return;
        }
        if (мир.getBlockState(цель).getBlock() != нужный) {
            this.убратьЦель(who);
            this.сброситьУдар();
            return;
        }
        double дотянуться = who.getEyePos().squaredDistanceTo(Vec3d.ofCenter((Vec3i)цель));
        if (дотянуться > 20.25 && this.дерево.contains(цель)) {
            double dx = who.getX() - ((double)цель.getX() + 0.5);
            double dz = who.getZ() - ((double)цель.getZ() + 0.5);
            double вверх = (double)цель.getY() + 0.5 - who.getEyeY();
            if (dx * dx + dz * dz <= 2.25 && вверх > 0.0 && вверх <= 6.0) {
                if (who.isOnGround()) {
                    who.getJumpControl().setActive();
                }
                дотянуться = 20.25;
            }
        }
        if (дотянуться > 20.25 && this.дерево.contains(цель) && this.строитьСтолб(who, мир, цель)) {
            this.ближеС = сейчас;
            this.дойтиДо = сейчас + 600L;
            this.цельПлан = цель;
            return;
        }
        if (дотянуться > 20.25) {
            boolean шевелится;
            if (!цель.equals(this.цельПлан)) {
                this.цельПлан = цель;
                this.дойтиДо = сейчас + 600L;
                this.ближе = дотянуться;
                this.ближеС = сейчас;
            }
            boolean bl = шевелится = who.getVelocity().lengthSquared() > 0.01;
            if (дотянуться < this.ближе - 1.0 || шевелится) {
                this.ближе = Math.min(this.ближе, дотянуться);
                this.ближеС = сейчас;
            } else if (сейчас - this.ближеС > 200L) {
                McFriend.LOGGER.info("Боря: заказ — к {} не подойти, беру следующую цель", цель.toShortString());
                who.stop();
                this.убратьЦель(who);
                this.сброситьУдар();
                this.цельПлан = null;
                this.дойтиДо = -1L;
                return;
            }
            if (сейчас > this.дойтиДо) {
                McFriend.LOGGER.info("Боря: заказ — до {} не дошёл за полминуты, беру следующую цель", цель.toShortString());
                who.stop();
                this.убратьЦель(who);
                this.сброситьУдар();
                this.цельПлан = null;
                this.дойтиДо = -1L;
                return;
            }
            if (this.trip < 0 || who.trip() != this.trip || сейчас > this.идтиДо) {
                BlockPos куда;
                BlockPos blockPos = куда = this.дерево.contains(цель) ? ДобычаПоЗаказу.подСтволом(мир, цель) : цель;
                if (!who.WalkTo(куда)) {
                    this.убратьЦель(who);
                    this.сброситьУдар();
                    this.цельПлан = null;
                    this.дойтиДо = -1L;
                    return;
                }
                this.trip = who.trip();
                this.идтиДо = сейчас + 600L;
            }
            return;
        }
        this.цельПлан = null;
        this.дойтиДо = -1L;
        BlockState состояние = мир.getBlockState(цель);
        if (!Breaking.breakable((BlockView)мир, цель, состояние)) {
            this.убратьЦель(who);
            this.сброситьУдар();
            return;
        }
        if (!цель.equals(this.бью)) {
            this.бью = цель;
            this.сделано = 0.0;
            this.взмах = 0;
            who.инструментДля(состояние);
        }
        if (!Breaking.сДобычей(состояние, инструмент = who.getMainHandStack())) {
            this.убратьЦель(who);
            this.сброситьУдар();
            if (++this.нечем >= 3) {
                McFriend.LOGGER.info("Боря: заказ — {} нечем добыть, прошу инструмент", заказ.блок());
                Remark.сказать(who, Lines.ШАХТА_ДАЙ_КИРКУ, null);
                заказ.сбросить();
            }
            return;
        }
        this.нечем = 0;
        Gaze.глазами(who, Vec3d.ofCenter((Vec3i)цель));
        who.копаетДелом();
        if (this.взмах++ % 6 == 0) {
            who.swingHand(Hand.MAIN_HAND);
        }
        double тиков = Math.max(1.0, Breaking.ticksКакНаЗемле((BlockView)мир, цель, состояние, (LivingEntity)who));
        this.сделано += 1.0 / тиков;
        мир.setBlockBreakingInfo(who.getId(), цель, Math.min(9, (int)(this.сделано * 10.0)));
        if (this.сделано < 1.0) {
            return;
        }
        мир.setBlockBreakingInfo(who.getId(), цель, -1);
        this.сброситьУдар();
        for (ItemStack дроп : Block.getDroppedStacks((BlockState)состояние, (ServerWorld)мир, (BlockPos)цель, null, (Entity)who, (ItemStack)инструмент)) {
            SimpleInventory мешок;
            Inventory inventory = who.bag();
            if (inventory instanceof SimpleInventory && (мешок = (SimpleInventory)inventory).addStack(дроп).isEmpty()) continue;
            Toss.подНоги((LivingEntity)who, дроп, Vec3d.ofCenter((Vec3i)цель));
        }
        мир.breakBlock(цель, false, (Entity)who);
        if (состояние.isIn(BlockTags.LOGS)) {
            this.запомнитьДерево(мир, цель, состояние.getBlock());
            this.дерево.remove(цель);
            if (заказ.добыто() + 1 >= заказ.надо() && !this.дерево.isEmpty()) {
                McFriend.LOGGER.info("Боря: заказ — дорубаю дерево: ещё {} бревна сверх заказа", (Object)this.дерево.size());
                заказ.дорубить(this.дерево.size());
                this.отдаюСколько += this.дерево.size();
            }
        }
        this.убратьЦель(who);
        заказ.добыл(1);
        ПодЗемлёй.Руда руда = ПодЗемлёй.руда(состояние);
        if (руда != null) {
            int уровень = MineProgress.добавитьОпыт(Добывает.вес(руда));
            McFriend.LOGGER.info("Боря: заказ — выкопал {}, +{} опыта шахты ({} из {}{})", new Object[]{руда.метка, Добывает.вес(руда), MineProgress.опыт(), MineProgress.нужноОпыта(), уровень > 0 ? ", уровень " + уровень : ""});
        }
        this.последнийДобыт = сейчас;
        if (!заказ.активен()) {
            Remark.сказать(who, Lines.ЗАКАЗ_ГОТОВО, null);
            who.stop();
        }
    }

    private boolean строитьСтолб(BoryaEntity who, ServerWorld мир, BlockPos цель) {
        double dx = who.getX() - ((double)цель.getX() + 0.5);
        double dz = who.getZ() - ((double)цель.getZ() + 0.5);
        double вверх = (double)цель.getY() + 0.5 - who.getEyeY();
        if (вверх <= 6.0 || dx * dx + dz * dz > 2.25 || this.столб.size() >= 24) {
            this.ставлюНа = null;
            return false;
        }
        long сейчас = мир.getTime();
        if (this.ставлюНа != null) {
            if (who.getY() >= (double)this.ставлюНа.getY() + 1.0) {
                ItemStack блок = this.блокДляСтолба(who);
                if (блок.isEmpty() || !мир.getBlockState(this.ставлюНа).isReplaceable()) {
                    this.ставлюНа = null;
                    return false;
                }
                if (Compat.smartNpcОхраняемыйБлок((World)мир, this.ставлюНа)) {
                    this.ставлюНа = null;
                    return false;
                }
                Block какой = ((BlockItem)блок.getItem()).getBlock();
                BlockState поставить = какой.getDefaultState();
                мир.setBlockState(this.ставлюНа, поставить);
                BlockSoundGroup звук = поставить.getSoundGroup();
                мир.playSound(null, this.ставлюНа, звук.getPlaceSound(), SoundCategory.BLOCKS, (звук.getVolume() + 1.0f) / 2.0f, звук.getPitch() * 0.8f);
                блок.decrement(1);
                who.swingHand(Hand.MAIN_HAND);
                this.столб.add(this.ставлюНа);
                if (this.столб.size() == 1) {
                    McFriend.LOGGER.info("Боря: заказ — до {} не достать, строю столб из {}", цель.toShortString(), какой.getName().getString());
                }
                this.ставлюНа = null;
                return true;
            }
            if (who.isOnGround() && сейчас > this.ставлюДо) {
                this.ставлюНа = null;
            }
            return true;
        }
        if (!who.isOnGround()) {
            return true;
        }
        BlockPos ноги = who.getBlockPos();
        if (!мир.getBlockState(ноги).isReplaceable() || !мир.getBlockState(ноги.up(2)).isReplaceable() || Compat.smartNpcОхраняемыйБлок((World)мир, ноги) || this.блокДляСтолба(who).isEmpty()) {
            return false;
        }
        who.stop();
        who.setVelocity(0.0, who.getVelocity().y, 0.0);
        who.setPosition((double)ноги.getX() + 0.5, who.getY(), (double)ноги.getZ() + 0.5);
        Gaze.глазами(who, Vec3d.ofCenter((Vec3i)цель));
        who.getJumpControl().setActive();
        this.ставлюНа = ноги;
        this.ставлюДо = сейчас + 20L;
        return true;
    }

    private ItemStack блокДляСтолба(BoryaEntity who) {
        Inventory inventory = who.bag();
        if (!(inventory instanceof Inventory)) {
            return ItemStack.EMPTY;
        }
        Inventory мешок = inventory;
        ItemStack запас = ItemStack.EMPTY;
        for (int i = 0; i < мешок.size(); ++i) {
            Item item;
            ItemStack с = мешок.getStack(i);
            if (с.isEmpty() || !((item = с.getItem()) instanceof BlockItem)) continue;
            BlockItem bi = (BlockItem)item;
            Block б = bi.getBlock();
            if (б == this.отдаюБлок) {
                return с;
            }
            if (!запас.isEmpty() || !б.getDefaultState().isFullCube((BlockView)who.getWorld(), BlockPos.ORIGIN) || б instanceof FallingBlock || б.getDefaultState().hasBlockEntity()) continue;
            запас = с;
        }
        return запас;
    }

    private void слезать(BoryaEntity who, ServerWorld мир) {
        boolean рядом;
        BlockPos верх;
        long сейчас = мир.getTime();
        if (this.слезаюС < 0L) {
            this.слезаюС = сейчас;
            this.разбираю = 0.0;
            McFriend.LOGGER.info("Боря: заказ — дерево готово, разбираю столб ({} бл.)", (Object)this.столб.size());
        }
        if (мир.getBlockState(верх = this.столб.get(this.столб.size() - 1)).isAir()) {
            this.столб.remove(this.столб.size() - 1);
            return;
        }
        boolean bl = рядом = who.getEyePos().squaredDistanceTo(Vec3d.ofCenter((Vec3i)верх)) <= 20.25;
        if (!рядом || сейчас - this.слезаюС > 20L * ((long)this.столб.size() + 10L)) {
            for (int i = this.столб.size() - 1; i >= 0; --i) {
                this.разобрать(who, мир, this.столб.get(i));
            }
            this.столб.clear();
            this.слезаюС = -1L;
            return;
        }
        if (!who.isOnGround()) {
            return;
        }
        BlockState состояние = мир.getBlockState(верх);
        who.инструментДля(состояние);
        Gaze.глазами(who, Vec3d.ofCenter((Vec3i)верх));
        if (this.взмах++ % 6 == 0) {
            who.swingHand(Hand.MAIN_HAND);
        }
        double тиков = Math.max(1.0, Breaking.ticksКакНаЗемле((BlockView)мир, верх, состояние, (LivingEntity)who));
        this.разбираю += 1.0 / тиков;
        мир.setBlockBreakingInfo(who.getId(), верх, Math.min(9, (int)(this.разбираю * 10.0)));
        if (this.разбираю < 1.0) {
            return;
        }
        мир.setBlockBreakingInfo(who.getId(), верх, -1);
        this.разобрать(who, мир, верх);
        this.столб.remove(this.столб.size() - 1);
        this.разбираю = 0.0;
        if (this.столб.isEmpty()) {
            this.слезаюС = -1L;
            McFriend.LOGGER.info("Боря: заказ — столб разобран");
        }
    }

    private void разобрать(BoryaEntity who, ServerWorld мир, BlockPos где) {
        SimpleInventory мешок;
        BlockState состояние = мир.getBlockState(где);
        if (состояние.isAir()) {
            return;
        }
        if (Compat.smartNpcОхраняемыйБлок((World)мир, где)) {
            return;
        }
        ItemStack вернуть = new ItemStack((ItemConvertible)состояние.getBlock().asItem());
        мир.breakBlock(где, false, (Entity)who);
        if (вернуть.isEmpty()) {
            return;
        }
        Inventory inventory = who.bag();
        if (!(inventory instanceof SimpleInventory) || !(мешок = (SimpleInventory)inventory).addStack(вернуть).isEmpty()) {
            Toss.подНоги((LivingEntity)who, вернуть, Vec3d.ofCenter((Vec3i)где));
        }
    }

    private void сброситьУдар() {
        this.бью = null;
        this.сделано = 0.0;
        this.взмах = 0;
    }

    private void убратьЦель(BoryaEntity who) {
        if (!this.цели.isEmpty()) {
            BlockPos была = this.цели.remove(0);
            this.дерево.remove(была);
        }
        this.упорядочить(who);
    }

    private void упорядочить(BoryaEntity who) {
        this.дерево.retainAll(this.цели);
        this.цели.sort(Comparator.comparingInt((BlockPos п) -> this.дерево.contains(п) ? 0 : 1).thenComparingDouble(п -> this.дерево.contains(п) ? (double)п.getY() : п.getSquaredDistance((Vec3i)who.getBlockPos())));
    }

    private static BlockPos подСтволом(ServerWorld мир, BlockPos бревно) {
        BlockPos.Mutable б = бревно.down().mutableCopy();
        for (int i = 0; i < 12 && б.getY() > мир.getBottomY(); ++i) {
            if (!мир.getBlockState(б.down()).getCollisionShape((BlockView)мир, б.down()).isEmpty()) {
                return б.toImmutable();
            }
            б.move(Direction.DOWN);
        }
        return бревно;
    }

    private void запомнитьДерево(ServerWorld мир, BlockPos срублен, Block порода) {
        ArrayDeque<BlockPos> очередь = new ArrayDeque<BlockPos>();
        HashSet<BlockPos> видел = new HashSet<BlockPos>();
        очередь.add(срублен);
        видел.add(срублен);
        int нашёл = 0;
        while (!очередь.isEmpty() && нашёл < 96) {
            BlockPos б = (BlockPos)очередь.poll();
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dy = -1; dy <= 1; ++dy) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        BlockPos с = б.add(dx, dy, dz);
                        if (!видел.add(с) || this.столб.contains(с) || Compat.smartNpcОхраняемыйБлок((World)мир, с) || мир.getBlockState(с).getBlock() != порода) continue;
                        очередь.add(с);
                        ++нашёл;
                        if (!this.цели.contains(с)) {
                            this.цели.add(с);
                        }
                        this.дерево.add(с);
                    }
                }
            }
        }
    }

    private void начатьПоиск(BoryaEntity who) {
        BlockPos центр = who.getBlockPos();
        ServerPlayerEntity владелец = ДобычаПоЗаказу.владелец(who);
        if (владелец != null && владелец.getServerWorld() == who.getWorld()) {
            центр = владелец.getBlockPos();
        }
        this.центрСкана = центр;
        this.сканер = BlockPos.iterateOutwards((BlockPos)центр, (int)32, (int)32, (int)32).iterator();
    }

    private void отдатьДобытое(BoryaEntity who) {
        if (this.отдаюБлок == null || this.отдаюБлок == Blocks.AIR || this.отдаюСколько <= 0) {
            return;
        }
        ServerPlayerEntity владелец = ДобычаПоЗаказу.владелец(who);
        int осталось = this.отдаюСколько;
        Inventory мешок = who.bag();
        for (int i = 0; i < мешок.size() && осталось > 0; ++i) {
            ItemStack стек = мешок.getStack(i);
            if (стек.isEmpty() || стек.getItem() != this.отдаюБлок.asItem()) continue;
            int взять = Math.min(стек.getCount(), осталось);
            ItemStack дать = стек.split(взять);
            осталось -= взять;
            if (дать.isEmpty()) continue;
            if (владелец != null && владелец.getServerWorld() == who.getWorld()) {
                владелец.getInventory().offerOrDrop(дать);
                continue;
            }
            who.dropStack(дать);
        }
        this.отдаюБлок = null;
        this.отдаюСколько = 0;
    }

    private static ServerPlayerEntity владелец(BoryaEntity who) {
        UUID ид = who.заказДобычи().хозяин();
        if (ид == null) {
            return null;
        }
        MinecraftServer сервер = who.getServer();
        return сервер == null ? null : сервер.getPlayerManager().getPlayer(ид);
    }

    private void искать(BoryaEntity who, ServerWorld мир, Block нужный) {
        Placed отметки = Placed.of(мир);
        ServerPlayerEntity владелец = ДобычаПоЗаказу.владелец(who);
        BlockPos рядом = владелец != null && владелец.getServerWorld() == who.getWorld() ? владелец.getBlockPos() : null;
        int низМира = мир.getBottomY();
        int верхМира = мир.getTopY();
        int просканировано = 0;
        while (this.сканер != null && this.сканер.hasNext() && просканировано++ < 1500) {
            BlockPos где = this.сканер.next();
            if (где.getY() < низМира || где.getY() >= верхМира || отметки.есть(где) || this.столб.contains(где) || Compat.smartNpcОхраняемыйБлок((World)мир, где) || !мир.isChunkLoaded(где.getX() >> 4, где.getZ() >> 4) || рядом != null && где.getSquaredDistance((Vec3i)рядом) > 1024.0 || мир.getBlockState(где).getBlock() != нужный) continue;
            BlockPos найден = где.toImmutable();
            if (мир.getBlockState(найден).isIn(BlockTags.LOGS)) {
                while (мир.getBlockState(найден.down()).getBlock() == нужный && !this.столб.contains(найден.down())) {
                    найден = найден.down();
                }
            }
            if (this.цели.contains(найден)) continue;
            this.цели.add(найден);
            if (this.сказалЦель) break;
            this.сказалЦель = true;
            McFriend.LOGGER.info("Боря: заказ — нашёл {} в {}, иду", who.заказДобычи().блок(), где.toShortString());
            break;
        }
        if (!this.цели.isEmpty()) {
            this.упорядочить(who);
        }
    }

    private static Block блок(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        Object полное = id.indexOf(58) < 0 ? "minecraft:" + id : id;
        Identifier и = Identifier.tryParse((String)полное);
        return и == null ? null : (Block)Registries.BLOCK.get(и);
    }
}

