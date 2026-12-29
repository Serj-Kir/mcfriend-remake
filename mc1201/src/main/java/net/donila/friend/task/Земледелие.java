/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.compat.Compat;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BranchPerks;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.SkillTiers;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Task;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public final class Земледелие
implements Task {
    static final int RANK = 2;
    private long следующая;
    private int начал;
    private int сделано;

    @Override
    public String name() {
        return "помогает на грядках";
    }

    @Override
    public int rank() {
        return 2;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        BlockPos центр;
        World world = who.getWorld();
        if (!(world instanceof ServerWorld) || who.isSleeping() || who.вОбмороке()) {
            return false;
        }
        if (world.getTime() < this.следующая) {
            return false;
        }
        PlayerEntity ты = world.getClosestPlayer((Entity)who, this.дальность());
        ServerWorld мир = (ServerWorld)world;
        if (ты != null && !ты.isSpectator()) {
            центр = ты.getBlockPos();
        } else if (who.дружит() && who.уДома()) {
            центр = who.getBlockPos();
        } else {
            return false;
        }
        if (this.найти(мир, центр, true) != null) {
            return true;
        }
        return this.семена(who) >= 0 && this.найти(мир, центр, false) != null;
    }

    private static int уровень() {
        return Math.max(1, SkillTiers.ступень("garden"));
    }

    private static double дальность() {
        return 8.0 + (double)Земледелие.уровень() * 2.0;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.начал = who.age;
        this.сделано = 0;
    }

    @Override
    public void tick(BoryaEntity who) {
        Vec3d центрЦели;
        ServerWorld мир = (ServerWorld)who.getWorld();
        PlayerEntity ты = мир.getClosestPlayer((Entity)who, this.дальность());
        BlockPos центр = ты != null && !ты.isSpectator() ? ты.getBlockPos() : who.getBlockPos();
        BlockPos цель = this.найти(мир, who.getBlockPos(), true);
        if (цель == null) {
            цель = this.найти(мир, who.getBlockPos(), false);
        }
        if (цель == null) {
            цель = this.найти(мир, центр, true);
            if (цель == null) {
                цель = this.найти(мир, центр, false);
            }
            if (цель != null) {
                who.WalkTo(цель);
            }
            return;
        }
        Vec3d глаза = who.getEyePos();
        if (глаза.distanceTo(центрЦели = Vec3d.ofCenter((Vec3i)цель)) > 4.0) {
            who.WalkTo(цель);
            return;
        }
        BlockHitResult луч = мир.raycast(new RaycastContext(глаза, центрЦели, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)who));
        if (луч.getType() != HitResult.Type.MISS && !луч.getBlockPos().equals(цель)) {
            who.WalkTo(цель);
            return;
        }
        if (Compat.smartNpcОхраняемыйБлок((World)мир, цель) || Compat.smartNpcОхраняемыйБлок((World)мир, цель.up())) {
            return;
        }
        BlockState state = мир.getBlockState(цель);
        boolean убрал = false;
        if (state.getBlock() instanceof CropBlock && ((CropBlock)state.getBlock()).isMature(state)) {
            мир.breakBlock(цель, true, (Entity)who, 0);
            убрал = true;
        } else {
            ItemStack семена;
            Block культура;
            int слот;
            BlockPos над = цель.up();
            if (мир.getBlockState(над).isAir() && (слот = this.семена(who)) >= 0 && (культура = this.культура(семена = who.bag().getStack(слот))) != null) {
                boolean неТратит;
                мир.setBlockState(над, (BlockState)культура.getDefaultState().with((Property)CropBlock.AGE, (Comparable)Integer.valueOf(0)), 3);
                int ур = Земледелие.уровень();
                boolean bl = неТратит = BranchPerks.есть("garden", "netherite_hoe") && мир.random.nextFloat() < 0.25f;
                if (!неТратит && (ур < 4 || мир.random.nextFloat() >= 0.15f * (float)(ур - 3))) {
                    who.bag().removeStack(слот, 1);
                }
                убрал = true;
            }
        }
        if (убрал) {
            ++this.сделано;
            if (this.сделано % 2 == 0) {
                BranchPoints.заработать(who, "garden", 1);
            }
            Remark.сказать(who, Lines.ЗЕМЛЕДЕЛИЕ, this);
            McFriend.LOGGER.info("Боря: грядки — {} в {}", (убрал ? "убрал урожай/посадил" : "ничего"), цель.toShortString());
        }
        long пауза = Math.max(30L, 80L - (long)Земледелие.уровень() * 10L);
        int этап = Math.max(1, SkillTiers.ступень("garden"));
        пауза = (long)((double)пауза * (1.0 - 0.2 * (double)(этап - 1)));
        if (BranchPerks.есть("garden", "diamond_hoe")) {
            пауза = (long)((double)пауза * 0.8);
        }
        this.следующая = мир.getTime() + пауза;
    }

    private BlockPos найти(ServerWorld мир, BlockPos ноги, boolean спелые) {
        BlockPos.Mutable к = new BlockPos.Mutable();
        int р = 5 + Земледелие.уровень();
        for (int dx = -р; dx <= р; ++dx) {
            for (int dz = -р; dz <= р; ++dz) {
                for (int dy = -3; dy <= 1; ++dy) {
                    BlockState state;
                    к.set(ноги.getX() + dx, ноги.getY() + dy, ноги.getZ() + dz);
                    if (Compat.smartNpcОхраняемыйБлок((World)мир, (BlockPos)к) || Compat.smartNpcОхраняемыйБлок((World)мир, к.up()) || !((state = мир.getBlockState((BlockPos)к)).getBlock() instanceof FarmlandBlock)) continue;
                    BlockState сверху = мир.getBlockState(к.up());
                    boolean годится = спелые ? сверху.getBlock() instanceof CropBlock && ((CropBlock)сверху.getBlock()).isMature(сверху) : сверху.isAir();
                    if (!годится) continue;
                    return (спелые ? к.up() : к).toImmutable();
                }
            }
        }
        return null;
    }

    private int семена(BoryaEntity who) {
        for (int i = 0; i < who.bag().size(); ++i) {
            if (this.культура(who.bag().getStack(i)) == null) continue;
            return i;
        }
        return -1;
    }

    private Block культура(ItemStack stack) {
        String путь;
        if (stack.isEmpty()) {
            return null;
        }
        String имя = switch (путь = Registries.ITEM.getId(stack.getItem()).getPath()) {
            case "wheat_seeds" -> "wheat";
            case "carrot" -> "carrots";
            case "potato" -> "potatoes";
            case "beetroot_seeds" -> "beetroots";
            case "melon_seeds" -> "melon_stem";
            case "pumpkin_seeds" -> "pumpkin_stem";
            case "torchflower_seeds" -> "torchflower_crop";
            case "pitcher_pod" -> "pitcher_crop";
            default -> null;
        };
        return имя == null ? null : (Block)Registries.BLOCK.get(new Identifier("minecraft", (String)имя));
    }

    @Override
    public void end(BoryaEntity who) {
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.сделано >= 3 + Земледелие.уровень() || who.age - this.начал > 1200;
    }
}

