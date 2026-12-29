/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.talk.Язык;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public final class BugReport {
    private static final String РЕПО = "https://github.com/Serj-Kir/mcfriend-remake/issues/new";
    private static final int МАКС_ССЫЛКА = 7000;

    private BugReport() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, окружение) -> dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)CommandManager.literal((String)"баг").requires(src -> src.hasPermissionLevel(2))).then(CommandManager.argument((String)"текст", (ArgumentType)StringArgumentType.greedyString()).executes(c -> BugReport.создать((ServerCommandSource)c.getSource(), StringArgumentType.getString((CommandContext)c, (String)"текст"))))));
    }

    private static String спрятать(String s) {
        String r = s.replaceAll("sk-[A-Za-z0-9_-]+", "sk-***");
        r = r.replaceAll("(?i)(\"apiKey\"\\s*:\\s*\")[^\"]*(\")", "$1***$2");
        r = r.replaceAll("(?i)(accessToken[=:]\\s*)[A-Za-z0-9._-]+", "$1***");
        return r;
    }

    private static String хвостЛога(Path gameDir) {
        return BugReport.хвостЛога(gameDir, 60);
    }

    private static String хвостЛога(Path gameDir, int сколько) {
        Path log = gameDir.resolve("logs/latest.log");
        if (!Files.exists(log, new LinkOption[0])) {
            return "(latest.log не найден)";
        }
        try {
            List<String> строки = Files.readAllLines(log, StandardCharsets.UTF_8);
            int от = Math.max(0, строки.size() - сколько);
            StringBuilder out = new StringBuilder();
            for (int i = от; i < строки.size(); ++i) {
                out.append(BugReport.спрятать(строки.get(i))).append('\n');
            }
            return out.toString();
        }
        catch (IOException e) {
            return "(не удалось прочитать лог: " + e.getMessage() + ")";
        }
    }

    private static String конфиг(Path gameDir) {
        Path file = gameDir.resolve("config/mcfriend.json");
        if (!Files.exists(file, new LinkOption[0])) {
            return "(конфиг не найден)";
        }
        try {
            return BugReport.спрятать(Files.readString(file, StandardCharsets.UTF_8));
        }
        catch (IOException e) {
            return "(не удалось прочитать конфиг: " + e.getMessage() + ")";
        }
    }

    private static String состояние(ServerCommandSource источник) {
        StringBuilder out = new StringBuilder();
        for (ServerWorld мир : источник.getServer().getWorlds()) {
            for (BoryaEntity боря : мир.getEntitiesByType(ModEntities.BORYA, b -> b.isAlive())) {
                out.append("- ").append(мир.getRegistryKey().getValue()).append(" ").append(боря.getBlockPos().toShortString()).append(", дело: ").append(боря.tasks().now()).append(", hp: ").append(String.format("%.1f/%.1f", Float.valueOf(боря.getHealth()), Float.valueOf(боря.getMaxHealth()))).append(", скука: ").append(String.format("%.0f", Float.valueOf(боря.скука()))).append(", отношение: ").append(String.format("%.1f", Float.valueOf(боря.отношение()))).append(", хозяин: ").append(боря.хозяин()).append('\n');
            }
        }
        return out.length() == 0 ? "(Боря не найден)" : out.toString();
    }

    private static String версия() {
        return FabricLoader.getInstance().getModContainer("mcfriend").map(контейнер -> контейнер.getMetadata().getVersion().getFriendlyString()).orElse("неизвестно");
    }

    private static int создать(ServerCommandSource источник, String текст) {
        Path gameDir = FabricLoader.getInstance().getGameDir();
        String версия = BugReport.версия();
        String состояние = BugReport.состояние(источник);
        String полный = BugReport.тело(текст, версия, состояние, BugReport.конфиг(gameDir), BugReport.хвостЛога(gameDir), true);
        try {
            Files.createDirectories(gameDir.resolve("config"), new FileAttribute[0]);
            Files.writeString(gameDir.resolve("config/mcfriend-last-bugreport.md"), (CharSequence)полный, StandardCharsets.UTF_8, new OpenOption[0]);
        }
        catch (IOException e) {
            источник.sendFeedback(() -> Text.literal((String)(Язык.т("Не смог сохранить копию отчёта: ") + e.getMessage())), false);
        }
        if (источник.getServer().isDedicated()) {
            источник.sendFeedback(() -> Text.literal((String)Язык.т("Отчёт сохранён: config/mcfriend-last-bugreport.md (сервер без браузера)")), false);
            return 1;
        }
        String url = BugReport.ссылка(текст, версия, состояние, gameDir);
        try {
            Util.getOperatingSystem().open(URI.create(url));
            источник.sendFeedback(() -> Text.literal((String)"Открыл короткую форму GitHub. Полный отчёт: config/mcfriend-last-bugreport.md, лог: logs/latest.log — перетащи оба файла в issue."), false);
        }
        catch (Exception e) {
            источник.sendFeedback(() -> Text.literal((String)(Язык.т("Не смог открыть браузер: ") + e.getMessage() + Язык.т(" — скопируй файл вручную"))), false);
        }
        return 1;
    }

    private static String тело(String текст, String версия, String состояние, String конфиг, String лог, boolean полный) {
        StringBuilder body = new StringBuilder();
        body.append("## Что не так\n\n").append(текст).append("\n\n");
        body.append("## Окружение\n\n").append("- Мод: Боря ").append(версия).append(" (mcfriend)\n").append("- Minecraft: 1.21.1, Java: ").append(System.getProperty("java.version")).append('\n').append("- ОС: ").append(System.getProperty("os.name")).append(' ').append(System.getProperty("os.version")).append('\n').append("- Загрузчик: Fabric\n\n");
        body.append("## Состояние Бори\n\n").append(состояние).append('\n');
        if (полный) {
            body.append("## Конфиг (секреты скрыты)\n\n```json\n").append(конфиг).append("\n```\n\n");
        }
        if (лог != null && !лог.isEmpty()) {
            body.append("## Последние строки latest.log (секреты скрыты)\n\n```\n").append(лог).append("\n```\n\n");
        } else {
            body.append("## Лог\n\nПриложи `logs/latest.log` к issue (перетащи файл в окно).\n\n");
        }
        body.append("Полный отчёт: `config/mcfriend-last-bugreport.md` — приложи его к issue.\n");
        return body.toString();
    }

    private static String ссылка(String текст, String версия, String состояние, Path gameDir) {
        String заголовок;
        String лог = BugReport.спрятать(BugReport.хвостЛога(gameDir, 12));
        Object описание = текст;
        while (true) {
            int короче;
            String url;
            if ((url = "https://github.com/Serj-Kir/mcfriend-remake/issues/new?title=" + BugReport.кодировать("[Баг " + версия + "] " + (заголовок = BugReport.заголовок((String)описание))) + "&body=" + BugReport.кодировать(BugReport.тело((String)описание, версия, состояние, "", лог, false))).length() <= 7000) {
                return url;
            }
            if (!лог.isEmpty()) {
                лог = "";
                continue;
            }
            if (((String)описание).length() <= 30 || (короче = Math.max(30, ((String)описание).length() * 2 / 3)) + 1 >= ((String)описание).length()) break;
            описание = ((String)описание).substring(0, короче) + "…";
        }
        return "https://github.com/Serj-Kir/mcfriend-remake/issues/new?title=" + BugReport.кодировать("[Баг " + версия + "] " + заголовок);
    }

    private static String заголовок(String текст) {
        String одна = текст.replace('\n', ' ').replace('\r', ' ').trim();
        return одна.length() > 80 ? одна.substring(0, 80) + "…" : одна;
    }

    private static String кодировать(String s) {
        StringBuilder out = new StringBuilder();
        for (byte b : s.getBytes(StandardCharsets.UTF_8)) {
            int c = b & 0xFF;
            if (c >= 97 && c <= 122 || c >= 65 && c <= 90 || c >= 48 && c <= 57 || c == 45 || c == 95 || c == 46 || c == 126) {
                out.append((char)c);
                continue;
            }
            if (c == 32) {
                out.append('+');
                continue;
            }
            out.append('%').append(String.format("%02X", c));
        }
        return out.toString();
    }
}

