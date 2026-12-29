/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.UUID;
import java.util.function.IntSupplier;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.WorldSkills;
import net.donila.friend.talk.Язык;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class SkillsCommand {
    private SkillsCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> {
            LiteralArgumentBuilder навыки = (LiteralArgumentBuilder)CommandManager.literal((String)"навыки").requires(кто -> кто.hasPermissionLevel(2));
            навыки.then(SkillsCommand.бойУровни());
            LiteralArgumentBuilder бой = CommandManager.literal((String)"бой");
            бой.then(SkillsCommand.бойУровни());
            навыки.then((ArgumentBuilder)бой);
            for (String[] ветка : new String[][]{{"сад", "garden"}, {"садовничество", "garden"}, {"стадо", "herd"}, {"животноводство", "herd"}, {"дружба", "friend"}, {"стройка", "build"}, {"строительство", "build"}}) {
                LiteralArgumentBuilder узел = CommandManager.literal((String)ветка[0]);
                SkillsCommand.уровниВетки((LiteralArgumentBuilder<ServerCommandSource>)узел, ветка[1]);
                навыки.then((ArgumentBuilder)узел);
            }
            LiteralArgumentBuilder шахта = CommandManager.literal((String)"шахта");
            LiteralArgumentBuilder шахтаУровень = CommandManager.literal((String)"уровень");
            шахтаУровень.executes(c -> SkillsCommand.уровниШахты((ServerCommandSource)c.getSource(), 1));
            RequiredArgumentBuilder сколькоШахты = CommandManager.argument((String)"сколько", (ArgumentType)IntegerArgumentType.integer((int)1, (int)100));
            сколькоШахты.executes(c -> SkillsCommand.уровниШахты((ServerCommandSource)c.getSource(), IntegerArgumentType.getInteger((CommandContext)c, (String)"сколько")));
            шахтаУровень.then((ArgumentBuilder)сколькоШахты);
            шахта.then((ArgumentBuilder)шахтаУровень);
            LiteralArgumentBuilder шахтаОпыт = CommandManager.literal((String)"опыт");
            RequiredArgumentBuilder сколькоОпыта = CommandManager.argument((String)"сколько", (ArgumentType)IntegerArgumentType.integer((int)1, (int)100000));
            сколькоОпыта.executes(c -> SkillsCommand.под((ServerCommandSource)c.getSource(), () -> {
                MineProgress.добавитьОпыт(IntegerArgumentType.getInteger((CommandContext)c, (String)"сколько"));
                return SkillsCommand.сказатьШахта((ServerCommandSource)c.getSource());
            }));
            шахтаОпыт.then((ArgumentBuilder)сколькоОпыта);
            шахта.then((ArgumentBuilder)шахтаОпыт);
            шахта.then(CommandManager.literal((String)"сброс").executes(c -> SkillsCommand.под((ServerCommandSource)c.getSource(), () -> {
                MineProgress.сброс();
                return SkillsCommand.сказатьШахта((ServerCommandSource)c.getSource());
            })));
            навыки.then((ArgumentBuilder)шахта);
            навыки.then(CommandManager.literal((String)"сброс").executes(c -> SkillsCommand.под((ServerCommandSource)c.getSource(), () -> {
                FightProgress.сброс();
                return SkillsCommand.сказать((ServerCommandSource)c.getSource());
            })));
            dispatcher.register(навыки);
        });
    }

    private static LiteralArgumentBuilder<ServerCommandSource> бойУровни() {
        LiteralArgumentBuilder уровень = CommandManager.literal((String)"уровень");
        уровень.executes(c -> SkillsCommand.уровни((ServerCommandSource)c.getSource(), 1));
        RequiredArgumentBuilder сколько = CommandManager.argument((String)"сколько", (ArgumentType)IntegerArgumentType.integer((int)1, (int)100));
        сколько.executes(c -> SkillsCommand.уровни((ServerCommandSource)c.getSource(), IntegerArgumentType.getInteger((CommandContext)c, (String)"сколько")));
        уровень.then((ArgumentBuilder)сколько);
        return уровень;
    }

    private static void уровниВетки(LiteralArgumentBuilder<ServerCommandSource> родитель, String ветка) {
        LiteralArgumentBuilder уровень = CommandManager.literal((String)"уровень");
        уровень.executes(c -> SkillsCommand.очкиВетки((ServerCommandSource)c.getSource(), ветка, 1));
        RequiredArgumentBuilder сколько = CommandManager.argument((String)"сколько", (ArgumentType)IntegerArgumentType.integer((int)1, (int)100));
        сколько.executes(c -> SkillsCommand.очкиВетки((ServerCommandSource)c.getSource(), ветка, IntegerArgumentType.getInteger((CommandContext)c, (String)"сколько")));
        уровень.then((ArgumentBuilder)сколько);
        родитель.then((ArgumentBuilder)уровень);
        родитель.then(CommandManager.literal((String)"сброс").executes(c -> SkillsCommand.под((ServerCommandSource)c.getSource(), () -> {
            OpenSkills.закрытьВетку(ветка);
            return SkillsCommand.сказатьВетку((ServerCommandSource)c.getSource(), ветка);
        })));
    }

    private static int уровни(ServerCommandSource откуда, int сколько) {
        return SkillsCommand.под(откуда, () -> {
            for (int i = 0; i < сколько; ++i) {
                FightProgress.плюсУровень();
            }
            return SkillsCommand.сказать(откуда);
        });
    }

    private static int сказать(ServerCommandSource откуда) {
        откуда.sendFeedback(() -> Text.literal((String)(Язык.т("Бой: уровень ") + FightProgress.уровень() + Язык.т(", очков ") + FightProgress.очки())), false);
        return 1;
    }

    private static int очкиВетки(ServerCommandSource откуда, String ветка, int сколько) {
        return SkillsCommand.под(откуда, () -> {
            BranchPoints.заработать(ветка, сколько);
            return SkillsCommand.сказатьВетку(откуда, ветка);
        });
    }

    private static int сказатьВетку(ServerCommandSource откуда, String ветка) {
        String имя = BranchPoints.название(ветка);
        откуда.sendFeedback(() -> Text.literal((String)(Язык.т(имя) + Язык.т(": очков ") + BranchPoints.очки(ветка) + Язык.т(", заработано ") + BranchPoints.заработано(ветка) + Язык.т(" из 5"))), false);
        return 1;
    }

    private static int уровниШахты(ServerCommandSource откуда, int сколько) {
        return SkillsCommand.под(откуда, () -> {
            for (int i = 0; i < сколько; ++i) {
                MineProgress.плюсУровень();
            }
            return SkillsCommand.сказатьШахта(откуда);
        });
    }

    private static int под(ServerCommandSource откуда, IntSupplier дело) {
        WorldSkills.под(SkillsCommand.владелец(откуда));
        try {
            int n = дело.getAsInt();
            return n;
        }
        finally {
            WorldSkills.назад();
        }
    }

    private static UUID владелец(ServerCommandSource откуда) {
        ServerPlayerEntity игрок = откуда.getPlayer();
        if (игрок == null) {
            return null;
        }
        BoryaEntity ближе = null;
        for (BoryaEntity б : откуда.getWorld().getEntitiesByType(ModEntities.BORYA, кто -> кто.isAlive() && игрок.getUuid().equals(кто.хозяин()))) {
            if (ближе != null && !(б.squaredDistanceTo((Entity)игрок) < ближе.squaredDistanceTo((Entity)игрок))) continue;
            ближе = б;
        }
        return ближе != null ? ближе.хозяин() : игрок.getUuid();
    }

    private static int сказатьШахта(ServerCommandSource откуда) {
        откуда.sendFeedback(() -> Text.literal((String)(Язык.т("Шахта: уровень ") + MineProgress.уровень() + Язык.т(", очков ") + MineProgress.очки() + Язык.т(", опыт ") + MineProgress.опыт() + Язык.т(" из ") + MineProgress.нужноОпыта())), false);
        return 1;
    }
}

