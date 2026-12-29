/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Talk;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class TalkCommand {
    private static final double NEAR = 32.0;

    private TalkCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> {
            LiteralArgumentBuilder ответ = (LiteralArgumentBuilder)CommandManager.literal((String)"answer").executes(c -> TalkCommand.новейший((CommandContext<ServerCommandSource>)c, -1));
            RequiredArgumentBuilder индекс = CommandManager.argument((String)"index", (ArgumentType)IntegerArgumentType.integer((int)-1));
            индекс.executes(c -> TalkCommand.новейший((CommandContext<ServerCommandSource>)c, IntegerArgumentType.getInteger((CommandContext)c, (String)"index")));
            ответ.then((ArgumentBuilder)индекс);
            RequiredArgumentBuilder строка = CommandManager.argument((String)"line", (ArgumentType)LongArgumentType.longArg((long)1L));
            RequiredArgumentBuilder старыйИндекс = CommandManager.argument((String)"index", (ArgumentType)IntegerArgumentType.integer((int)-1));
            старыйИндекс.executes(TalkCommand::answer);
            строка.then((ArgumentBuilder)старыйИндекс);
            ответ.then((ArgumentBuilder)строка);
            LiteralArgumentBuilder корень = CommandManager.literal((String)"mcfriend");
            корень.then((ArgumentBuilder)ответ);
            корень.then(CommandManager.literal((String)"talk").executes(TalkCommand::test));
            dispatcher.register(корень);
        });
    }

    private static int новейший(CommandContext<ServerCommandSource> context, int index) throws CommandSyntaxException {
        ServerPlayerEntity player;
        Talk.Reply reply = Talk.answerNewest(index, player = ((ServerCommandSource)context.getSource()).getPlayerOrThrow());
        player.sendMessage((Text)Text.literal((String)(reply.taken() ? "→ " + reply.text() : "(" + reply.text() + ")")).formatted(Formatting.GRAY));
        return reply.taken() ? 1 : 0;
    }

    private static int answer(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = ((ServerCommandSource)context.getSource()).getPlayerOrThrow();
        Talk.Reply reply = Talk.answer(LongArgumentType.getLong(context, (String)"line"), IntegerArgumentType.getInteger(context, (String)"index"), player);
        player.sendMessage((Text)Text.literal((String)(reply.taken() ? "→ " + reply.text() : "(" + reply.text() + ")")).formatted(Formatting.GRAY));
        return reply.taken() ? 1 : 0;
    }

    private static int test(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = ((ServerCommandSource)context.getSource()).getPlayerOrThrow();
        BoryaEntity who = null;
        double best = 1024.0;
        for (BoryaEntity one : player.getServerWorld().getNonSpectatingEntities(BoryaEntity.class, player.getBoundingBox().expand(32.0))) {
            double distance = one.squaredDistanceTo((Entity)player);
            if (!(distance < best)) continue;
            best = distance;
            who = one;
        }
        if (who == null) {
            player.sendMessage((Text)Text.literal((String)"(Бори рядом нет)").formatted(Formatting.GRAY));
            return 0;
        }
        BoryaEntity speaker = who;
        Talk.Line line = Talk.begin(speaker, player, "проверка", "Проверка разговора. Выбери ответ или промолчи.", List.of("да", "нет", "не знаю"), true, 20, speaker.switched("говорить через ЛЛМ"), null);
        line.then = answer -> player.sendMessage((Text)Text.literal((String)("<" + speaker.getName().getString() + "> понял: «" + answer + "»")));
        return 1;
    }
}

