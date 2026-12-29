/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public final class Рыбалка
implements Task {
    static final int RANK = 2;
    private static final int ЛОВИТЬ_ДО = 1400;
    private static final int ДО_ПЕРВОГО = 200;
    private static final int МЕЖДУ_РЫБАМИ = 300;
    private static final int РАЗБРОС_РЫБЫ = 400;
    private static final double ДО_ВОДЫ = 4.0;
    private BlockPos вода;
    private BlockPos берег;
    private int конец;
    private int поймал;
    private boolean сказал;
    private int следующийУлов;
    private boolean забросил;
    private ItemStack былоВЛевой = ItemStack.EMPTY;
    private boolean держуУдочку;
    private long следующая;

    @Override
    public String name() {
        return "ловит рыбу";
    }

    @Override
    public int rank() {
        return 2;
    }

    @Override
    public boolean держит(BoryaEntity who) {
        return this.держуУдочку;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        BlockPos центр;
        if (!BoryaSkills.есть("рыбалка") || who.isSleeping() || who.вОбмороке() || who.ordered() || (long)who.age < this.следующая) {
            return false;
        }
        if (!Рыбалка.естьУдочка(who)) {
            return false;
        }
        World world = who.getWorld();
        if (!(world instanceof ServerWorld)) {
            return false;
        }
        PlayerEntity ты = Рыбалка.свой(who, 12.0);
        BlockPos blockPos = центр = ты != null ? ты.getBlockPos() : who.getBlockPos();
        if (ты == null && !who.уДома() && !who.рыбачитьПросили()) {
            return false;
        }
        return this.найтиВоду((ServerWorld)world, центр) != null;
    }

    private static PlayerEntity свой(BoryaEntity who, double радиус) {
        PlayerEntity ты = who.getWorld().getClosestPlayer((Entity)who, радиус);
        return ты != null && !ты.isSpectator() && ты.isAlive() && who.мой(ты) ? ты : null;
    }

    private BlockPos найтиВоду(ServerWorld мир, BlockPos центр) {
        BlockPos.Mutable к = new BlockPos.Mutable();
        BlockPos лучшее = null;
        double ближе = Double.MAX_VALUE;
        for (int dy = -3; dy <= 2; ++dy) {
            for (int dx = -8; dx <= 8; ++dx) {
                for (int dz = -8; dz <= 8; ++dz) {
                    double д;
                    BlockPos над;
                    к.set(центр.getX() + dx, центр.getY() + dy, центр.getZ() + dz);
                    if (!мир.getFluidState((BlockPos)к).isIn(FluidTags.WATER) || !мир.getFluidState(над = к.up()).isEmpty() || !мир.getBlockState(над).getCollisionShape((BlockView)мир, над).isEmpty() || мир.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, к.getX(), к.getZ()) > к.getY() + 1 || !((д = к.getSquaredDistance((Vec3i)центр)) < ближе)) continue;
                    ближе = д;
                    лучшее = к.toImmutable();
                }
            }
        }
        return лучшее;
    }

    private BlockPos найтиБерег(ServerWorld мир, BlockPos вода) {
        BlockPos лучшее = null;
        double ближе = Double.MAX_VALUE;
        double рост = 1.8;
        for (int dy = -1; dy <= 1; ++dy) {
            for (int dx = -3; dx <= 3; ++dx) {
                for (int dz = -3; dz <= 3; ++dz) {
                    double д;
                    BlockPos ноги = Spots.ground((BlockView)мир, вода.getX() + dx, вода.getZ() + dz, вода.getY() + dy, 1, 1, рост);
                    if (ноги == null || !мир.getFluidState(ноги).isEmpty() || !мир.getFluidState(ноги.up()).isEmpty() || (д = Vec3d.ofCenter((Vec3i)ноги).squaredDistanceTo(Vec3d.ofCenter((Vec3i)вода))) > 9.0 || д >= ближе) continue;
                    ближе = д;
                    лучшее = ноги.toImmutable();
                }
            }
        }
        return лучшее;
    }

    static boolean естьУдочка(BoryaEntity who) {
        if (who.getMainHandStack().isOf(Items.FISHING_ROD) || who.getOffHandStack().isOf(Items.FISHING_ROD)) {
            return true;
        }
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack стек = who.bag().getStack(i);
            if (стек.isEmpty() || !стек.isOf(Items.FISHING_ROD)) continue;
            return true;
        }
        return false;
    }

    private boolean взятьУдочку(BoryaEntity who) {
        if (who.getMainHandStack().isOf(Items.FISHING_ROD) || who.getOffHandStack().isOf(Items.FISHING_ROD)) {
            return true;
        }
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack стек = who.bag().getStack(i);
            if (стек.isEmpty() || !стек.isOf(Items.FISHING_ROD)) continue;
            ItemStack одна = стек.copyWithCount(1);
            ItemStack остаток = стек.copy();
            остаток.decrement(1);
            who.bag().setStack(i, остаток.isEmpty() ? ItemStack.EMPTY : остаток);
            this.былоВЛевой = who.getOffHandStack();
            who.equipStack(EquipmentSlot.OFFHAND, одна);
            who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.0f);
            this.держуУдочку = true;
            return true;
        }
        return false;
    }

    private void убратьУдочку(BoryaEntity who) {
        ItemStack остаток;
        if (!this.держуУдочку) {
            return;
        }
        this.держуУдочку = false;
        ItemStack вРуке = who.getOffHandStack();
        who.equipStack(EquipmentSlot.OFFHAND, this.былоВЛевой);
        who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.085f);
        this.былоВЛевой = ItemStack.EMPTY;
        if (вРуке.isOf(Items.FISHING_ROD) && !(остаток = who.stow(вРуке.copy())).isEmpty()) {
            who.dropStack(остаток);
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        ServerWorld мир = (ServerWorld)who.getWorld();
        PlayerEntity ты = Рыбалка.свой(who, 12.0);
        BlockPos центр = ты != null ? ты.getBlockPos() : who.getBlockPos();
        this.вода = this.найтиВоду(мир, центр);
        BlockPos blockPos = this.берег = this.вода == null ? null : this.найтиБерег(мир, this.вода);
        if (this.берег == null) {
            this.вода = null;
        }
        this.конец = who.age + 1400;
        this.поймал = 0;
        this.сказал = false;
        this.забросил = false;
        this.следующийУлов = who.age + 200;
        this.былоВЛевой = ItemStack.EMPTY;
        this.держуУдочку = false;
        this.взятьУдочку(who);
        if (this.берег != null) {
            who.WalkTo(this.берег);
        } else if (this.вода != null) {
            who.WalkTo(this.вода);
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        ServerWorld мир;
        ItemStack готовое;
        if (!this.сказал) {
            this.сказал = Remark.сказать(who, Lines.РЫБАЛКА, this);
        }
        if (this.вода == null) {
            return;
        }
        BlockPos место = this.берег != null ? this.берег : this.вода;
        PlayerEntity ты = Рыбалка.свой(who, 12.0);
        if (ты != null && !(готовое = Рыбалка.взятьГотовое(who)).isEmpty()) {
            Toss.подНоги((LivingEntity)who, готовое, ты.getEyePos());
            return;
        }
        if (who.squaredDistanceTo(Vec3d.ofCenter((Vec3i)место)) > 16.0) {
            who.WalkTo(место);
            return;
        }
        who.getLookControl().lookAt(Vec3d.ofCenter((Vec3i)this.вода));
        if (!this.забросил) {
            this.забросил = true;
            who.swingHand(Hand.OFF_HAND);
            World world = who.getWorld();
            if (world instanceof ServerWorld) {
                мир = (ServerWorld)world;
                мир.playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.ENTITY_FISHING_BOBBER_THROW, SoundCategory.NEUTRAL, 0.5f, 1.0f);
                мир.spawnParticles((ParticleEffect)ParticleTypes.FISHING, (double)this.вода.getX() + 0.5, (double)this.вода.getY() + 0.92, (double)this.вода.getZ() + 0.5, 3, 0.15, 0.02, 0.15, 0.0);
            }
            return;
        }
        if (who.age < this.следующийУлов) {
            World world;
            if (who.age % 20 == 0 && (world = who.getWorld()) instanceof ServerWorld) {
                мир = (ServerWorld)world;
                мир.spawnParticles((ParticleEffect)ParticleTypes.FISHING, (double)this.вода.getX() + 0.5, (double)this.вода.getY() + 0.92, (double)this.вода.getZ() + 0.5, 1, 0.08, 0.01, 0.08, 0.0);
            }
            if (who.age % 30 == 0) {
                who.swingHand(Hand.OFF_HAND);
            }
            return;
        }
        this.поймать(who);
        this.следующийУлов = who.age + 300 + who.getRandom().nextInt(401);
        this.забросил = false;
    }

    private void поймать(BoryaEntity who) {
        World world;
        int сколько = BoryaSkills.есть("улов") ? 2 : 1;
        ItemStack рыба = new ItemStack((ItemConvertible)(who.getRandom().nextBoolean() ? Items.COD : Items.SALMON), сколько);
        ItemStack остаток = who.stow(рыба);
        if (!остаток.isEmpty()) {
            McFriend.LOGGER.info("Боря: поймал рыбу, но мешок полон — улов пропал");
        }
        if ((world = who.getWorld()) instanceof ServerWorld) {
            ServerWorld мир = (ServerWorld)world;
            мир.playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.ENTITY_FISHING_BOBBER_SPLASH, SoundCategory.NEUTRAL, 0.6f, 1.0f);
        }
        who.swingHand(Hand.OFF_HAND);
        ++this.поймал;
        McFriend.LOGGER.info("Боря: поймал рыбу — {}", рыба.getItem().getName().getString());
    }

    private static ItemStack взятьГотовое(BoryaEntity who) {
        ItemStack взял = Toss.take(who.bag(), new ItemStack((ItemConvertible)Items.COOKED_COD), 1);
        if (!взял.isEmpty()) {
            return взял;
        }
        return Toss.take(who.bag(), new ItemStack((ItemConvertible)Items.COOKED_SALMON), 1);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.вода == null || who.age >= this.конец || this.поймал >= 4 || who.isSleeping() || who.вОбмороке();
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
        this.следующая = who.age + 1800;
        this.убратьУдочку(who);
    }
}

