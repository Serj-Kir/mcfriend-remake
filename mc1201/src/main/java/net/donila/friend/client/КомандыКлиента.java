/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.donila.friend.client.MarkScreen;
import net.donila.friend.mind.Llm;
import net.donila.friend.mind.Settings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;

@Environment(value=EnvType.CLIENT)
public final class КомандыКлиента {
    private КомандыКлиента() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((команды, среда) -> {
            команды.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal((String)"ии").executes(с -> КомандыКлиента.показать((FabricClientCommandSource)с.getSource()))).then(ClientCommandManager.literal((String)"адрес").then(ClientCommandManager.argument((String)"url", (ArgumentType)StringArgumentType.greedyString()).executes(с -> КомандыКлиента.адрес((FabricClientCommandSource)с.getSource(), StringArgumentType.getString((CommandContext)с, (String)"url")))))).then(ClientCommandManager.literal((String)"ключ").then(ClientCommandManager.argument((String)"ключ", (ArgumentType)StringArgumentType.greedyString()).executes(с -> КомандыКлиента.ключ((FabricClientCommandSource)с.getSource(), StringArgumentType.getString((CommandContext)с, (String)"ключ")))))).then(ClientCommandManager.literal((String)"модель").then(ClientCommandManager.argument((String)"модель", (ArgumentType)StringArgumentType.greedyString()).executes(с -> КомандыКлиента.модель((FabricClientCommandSource)с.getSource(), StringArgumentType.getString((CommandContext)с, (String)"модель")))))).then(ClientCommandManager.literal((String)"проверь").executes(с -> КомандыКлиента.проверить((FabricClientCommandSource)с.getSource()))));
            команды.register((LiteralArgumentBuilder)ClientCommandManager.literal((String)"отметка").executes(с -> {
                MarkScreen.открыть(((FabricClientCommandSource)с.getSource()).getClient());
                return 1;
            }));
        });
    }

    private static void сказать(FabricClientCommandSource куда, String текст) {
        куда.sendFeedback((Text)Text.literal((String)текст));
    }

    private static int показать(FabricClientCommandSource куда) {
        Settings s = Settings.get();
        КомандыКлиента.сказать(куда, "ИИ: " + (s.настроен() ? "настроен" : "не настроен"));
        КомандыКлиента.сказать(куда, "адрес: " + (s.url == null || s.url.isBlank() ? "—" : s.url));
        КомандыКлиента.сказать(куда, "модель: " + (s.model == null || s.model.isBlank() ? "—" : s.model));
        КомандыКлиента.сказать(куда, "ключ: " + (s.apiKey == null || s.apiKey.isBlank() ? "не задан (годится для localhost)" : "задан"));
        КомандыКлиента.сказать(куда, "Сменить: /ии адрес <url> · /ии ключ <ключ> · /ии модель <имя> · /ии проверь");
        return 1;
    }

    private static int адрес(FabricClientCommandSource куда, String url) {
        String чисто = url.trim();
        if (!чисто.startsWith("http://") && !чисто.startsWith("https://")) {
            КомандыКлиента.сказать(куда, "Адрес должен начинаться с http:// или https:// (например https://openrouter.ai/api/v1/chat/completions)");
            return 0;
        }
        Settings s = Settings.get();
        s.url = чисто;
        s.save();
        КомандыКлиента.сказать(куда, "Адрес ИИ: " + чисто);
        return 1;
    }

    private static int ключ(FabricClientCommandSource куда, String ключ) {
        Settings s = Settings.get();
        s.apiKey = ключ.trim();
        s.save();
        КомандыКлиента.сказать(куда, s.apiKey.isEmpty() ? "Ключ ИИ убран (годится только локальный сервер)" : "Ключ ИИ сохранён");
        return 1;
    }

    private static int модель(FabricClientCommandSource куда, String модель) {
        Settings s = Settings.get();
        s.model = модель.trim();
        s.save();
        КомандыКлиента.сказать(куда, "Модель ИИ: " + s.model);
        return 1;
    }

    private static int проверить(FabricClientCommandSource куда) {
        Settings s = Settings.get();
        if (!s.настроен()) {
            КомандыКлиента.сказать(куда, "ИИ не настроен: задай /ии адрес, /ии модель и (для чужих серверов) /ии ключ");
            return 0;
        }
        КомандыКлиента.сказать(куда, "Спрашиваю модель…");
        Llm.спросить("Отвечай одним коротким словом.", "Скажи «готов»", ответ -> куда.getClient().execute(() -> КомандыКлиента.сказать(куда, "ИИ ответил: " + ответ)), ошибка -> куда.getClient().execute(() -> КомандыКлиента.сказать(куда, "ИИ не ответил: " + ошибка.getMessage())));
        return 1;
    }
}

