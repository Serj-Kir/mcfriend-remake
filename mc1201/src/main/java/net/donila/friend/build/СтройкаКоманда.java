/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.build;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.box.Box;
import net.donila.friend.build.Проект;
import net.donila.friend.build.Чертёж;
import net.donila.friend.compat.Compat;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.talk.Язык;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class СтройкаКоманда {
    private СтройкаКоманда() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)CommandManager.literal((String)"строй").then(CommandManager.literal((String)"дом").executes(c -> СтройкаКоманда.заказать((ServerCommandSource)c.getSource(), "дом")))).then(CommandManager.literal((String)"торг").executes(c -> СтройкаКоманда.заказать((ServerCommandSource)c.getSource(), "торг")))).then(CommandManager.literal((String)"фарма").executes(c -> СтройкаКоманда.заказать((ServerCommandSource)c.getSource(), "фарма")))).then(CommandManager.literal((String)"ферма").executes(c -> СтройкаКоманда.заказать((ServerCommandSource)c.getSource(), "фарма")))).then(CommandManager.literal((String)"ферму").executes(c -> СтройкаКоманда.заказать((ServerCommandSource)c.getSource(), "фарма")))).then(CommandManager.literal((String)"стоп").executes(c -> СтройкаКоманда.заказать((ServerCommandSource)c.getSource(), "стоп")))));
    }

    private static int заказать(ServerCommandSource источник, String слово) {
        ServerWorld мир = источник.getWorld();
        ServerPlayerEntity игрок = источник.getPlayer();
        if (игрок == null) {
            источник.sendMessage((Text)Text.literal((String)Язык.т("Команду можно вызвать только в игре.")));
            return 0;
        }
        if ("стоп".equalsIgnoreCase(слово)) {
            for (BoryaEntity боря : мир.getEntitiesByType(ModEntities.BORYA, arg_0 -> СтройкаКоманда.lambda$заказать$7((PlayerEntity)игрок, arg_0))) {
                боря.стройки().clear();
                боря.stop();
            }
            источник.sendMessage((Text)Text.literal((String)Язык.т("Боря больше не строит.")));
            return 1;
        }
        Чертёж.Вид вид = Чертёж.Вид.из(слово);
        if (вид == null) {
            источник.sendMessage((Text)Text.literal((String)Язык.т("Такого чертежа нет: ферма (фарма), дом или торг.")));
            return 0;
        }
        BoryaEntity боря = СтройкаКоманда.свой(мир, игрок.getUuid());
        if (боря == null) {
            источник.sendMessage((Text)Text.literal((String)Язык.т("Рядом нет твоего Бори.")));
            return 0;
        }
        if (боря.стройки().первый() != null) {
            источник.sendMessage((Text)Text.literal((String)Язык.т("Боря ещё достраивает прошлую постройку. '/строй стоп' — отменить.")));
            return 0;
        }
        Чертёж чертёж = Чертёж.of(вид);
        BlockPos сундук = СтройкаКоманда.сундук(мир, игрок.getBlockPos(), чертёж);
        if (сундук == null) {
            источник.sendMessage((Text)Text.literal((String)(Язык.т("Положи рядом сундук с материалами (в радиусе 10 блоков). Нужно для «") + Язык.т(вид.ключ) + Язык.т("»: ") + СтройкаКоманда.материалы(чертёж))));
            return 0;
        }
        BlockPos место = СтройкаКоманда.площадка(мир, (PlayerEntity)игрок, чертёж);
        if (место == null) {
            источник.sendMessage((Text)Text.literal((String)Язык.т("Место занято — выбери площадку почище.")));
            return 0;
        }
        боря.stop();
        боря.стройки().заказать(new Проект(вид, место, сундук, игрок.getUuid()));
        источник.sendMessage((Text)Text.literal((String)(Язык.т("Боря начал строить: ") + Язык.т(вид.ключ) + Язык.т(". Нужно: ") + СтройкаКоманда.материалы(чертёж) + Язык.т(". Материалы берёт из сундука."))));
        return 1;
    }

    private static String материалы(Чертёж чертёж) {
        StringBuilder список = new StringBuilder();
        for (Map.Entry<Item, Integer> пара : чертёж.цена().entrySet()) {
            if (список.length() > 0) {
                список.append(", ");
            }
            список.append(пара.getKey().getName().getString()).append(" ×").append(пара.getValue());
        }
        return список.length() == 0 ? Язык.т("ничего") : список.toString();
    }

    private static BlockPos площадка(ServerWorld мир, PlayerEntity игрок, Чертёж чертёж) {
        BlockPos ноги = игрок.getBlockPos();
        Direction лицом = игрок.getHorizontalFacing();
        Direction[] стороны = new Direction[]{лицом, лицом.rotateYCounterclockwise(), лицом.rotateYClockwise(), лицом.getOpposite()};
        for (int даль = 4; даль <= 10; ++даль) {
            for (Direction сторона : стороны) {
                BlockPos центр = ноги.offset(сторона, даль);
                if (!СтройкаКоманда.свободно(мир, центр, чертёж)) continue;
                return центр;
            }
        }
        return null;
    }

    private static boolean свободно(ServerWorld мир, BlockPos центр, Чертёж чертёж) {
        if (!мир.getBlockState(центр.down()).isSolidBlock((BlockView)мир, центр.down())) {
            return false;
        }
        for (Чертёж.Элемент э : чертёж.элементы()) {
            BlockPos где = центр.add((Vec3i)э.смещение());
            if (Compat.smartNpcОхраняемыйБлок((World)мир, где)) {
                return false;
            }
            BlockState состояние = мир.getBlockState(где);
            if (состояние.isAir() || состояние.isReplaceable() || э.y() == 0 && СтройкаКоманда.природное(состояние)) continue;
            return false;
        }
        return true;
    }

    private static boolean природное(BlockState состояние) {
        return состояние.isOf(Blocks.DIRT) || состояние.isOf(Blocks.GRASS_BLOCK) || состояние.isOf(Blocks.COARSE_DIRT) || состояние.isOf(Blocks.PODZOL) || состояние.isOf(Blocks.MYCELIUM) || состояние.isOf(Blocks.STONE) || состояние.isOf(Blocks.SAND) || состояние.isOf(Blocks.GRAVEL) || состояние.isOf(Blocks.CLAY) || состояние.isOf(Blocks.SNOW_BLOCK) || состояние.isOf(Blocks.FARMLAND) || состояние.isOf(Blocks.DIRT_PATH);
    }

    private static BoryaEntity свой(ServerWorld мир, UUID ids) {
        Iterator iterator = мир.getEntitiesByType(ModEntities.BORYA, б -> б.isAlive() && ids.equals(б.хозяин())).iterator();
        if (iterator.hasNext()) {
            BoryaEntity б2 = (BoryaEntity)iterator.next();
            return б2;
        }
        return null;
    }

    private static BlockPos сундук(ServerWorld мир, BlockPos центр, Чертёж чертёж) {
        BlockPos ближайший = null;
        double ближайшее = Double.MAX_VALUE;
        BlockPos сМатериалами = null;
        int лучшаяПольза = 0;
        double лучшееРасстояние = Double.MAX_VALUE;
        for (BlockPos где : BlockPos.iterate((int)(центр.getX() - 10), (int)(центр.getY() - 5), (int)(центр.getZ() - 10), (int)(центр.getX() + 10), (int)(центр.getY() + 5), (int)(центр.getZ() + 10))) {
            Inventory ящик;
            BlockState состояние;
            Block блок;
            if (!мир.isChunkLoaded(где.getX() >> 4, где.getZ() >> 4) || Compat.smartNpcОхраняемыйБлок((World)мир, где) || !((блок = (состояние = мир.getBlockState(где)).getBlock()) instanceof ChestBlock) && !(блок instanceof BarrelBlock) && !Compat.createХранилищеБлок(состояние) || (ящик = Box.at((World)мир, где)) == null) continue;
            double d = где.getSquaredDistance((Vec3i)центр);
            if (d < ближайшее) {
                ближайшее = d;
                ближайший = где;
            }
            int польза = 0;
            for (Map.Entry<Item, Integer> пара : чертёж.цена().entrySet()) {
                польза += Math.min(Box.count(ящик, с -> с.getItem() == пара.getKey()), пара.getValue());
            }
            if (польза <= 0 || польза <= лучшаяПольза && (польза != лучшаяПольза || !(d < лучшееРасстояние))) continue;
            лучшаяПольза = польза;
            лучшееРасстояние = d;
            сМатериалами = где;
        }
        return сМатериалами != null ? сМатериалами : ближайший;
    }

    private static /* synthetic */ boolean lambda$заказать$7(PlayerEntity игрок, BoryaEntity б) {
        return б.isAlive() && б.хозяин() != null && б.хозяин().equals(игрок.getUuid());
    }
}

