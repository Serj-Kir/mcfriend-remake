/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mind;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import net.donila.friend.McFriend;
import net.fabricmc.loader.api.FabricLoader;

public class Settings {
    public String url = "https://anymodel.org/v1/chat/completions";
    public String apiKey = "";
    public String model = "am/nemotron-3-ultra-550b-a55b";
    public double temperature = 0.7;
    public int maxTokens = 160;
    public int timeoutSeconds = 30;
    public boolean enabled = true;
    public boolean boryaAi = true;
    public int aiPauseSeconds = 90;
    public double hearingRange = 16.0;
    public boolean explain = true;
    public boolean showPaths = true;
    public boolean lay = false;
    public int layPause = 8;
    public int ownLoading = 4;
    public double satietyPerMinute = 0.5;
    public double attentionPerMinute = 0.2;
    public double energyPerMinute = 0.14285714285714285;
    public int eatPause = 6;
    public int talkPause = 30;
    public double pickupReach = 1.5;
    public boolean panelOpen = true;
    public boolean ownerOnly = true;
    public boolean lowGraphics = false;
    public boolean compatMods = true;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Settings current;
    public double idleStandMinSeconds = 4.0;
    public double idleStandMaxSeconds = 15.0;
    public double idleStandAgainChance = 0.4;
    public double idleShortWalkChance = 0.7;
    public double idleLookAroundMinSeconds = 1.5;
    public double idleLookAroundMaxSeconds = 5.0;
    public double idleStepAsideChance = 0.15;

    public int layPause() {
        return Math.max(0, Math.min(40, this.layPause));
    }

    public int ownLoading() {
        return Math.max(2, Math.min(10, this.ownLoading));
    }

    public double satietyPerMinute() {
        return Math.max(0.0, Math.min(10.0, this.satietyPerMinute));
    }

    public double energyPerMinute() {
        return Math.max(0.0, Math.min(10.0, this.energyPerMinute));
    }

    public double attentionPerMinute() {
        return Math.max(0.0, Math.min(10.0, this.attentionPerMinute));
    }

    public int eatPause() {
        return Math.max(1, Math.min(40, this.eatPause));
    }

    public int talkPause() {
        return Math.max(0, Math.min(200, this.talkPause));
    }

    public double pickupReach() {
        return Math.max(0.0, Math.min(8.0, this.pickupReach));
    }

    public static Settings get() {
        if (current == null) {
            current = Settings.load();
        }
        return current;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("mcfriend.json");
    }

    private static Settings load() {
        Path path = Settings.file();
        boolean был = Files.exists(path, new LinkOption[0]);
        Settings loaded = null;
        if (был) {
            try {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                loaded = (Settings)GSON.fromJson(json, Settings.class);
            }
            catch (Exception e) {
                McFriend.LOGGER.warn("Не смог прочитать {}, беру значения по умолчанию: {}", path, e.getMessage());
            }
        }
        if (loaded == null) {
            loaded = new Settings();
        }
        loaded.url = Settings.выбрать(System.getenv("MCFRIEND_LLM_URL"), loaded.url, "https://anymodel.org/v1/chat/completions");
        loaded.model = Settings.выбрать(System.getenv("MCFRIEND_LLM_MODEL"), loaded.model, "am/nemotron-3-ultra-550b-a55b");
        loaded.apiKey = Settings.выбрать(System.getenv("MCFRIEND_LLM_KEY"), loaded.apiKey, "");
        if (!был) {
            loaded.save();
        }
        McFriend.LOGGER.info("Настройки прочитаны: {} (AI {})", path, (loaded.настроен() ? "включён" : "не настроен"));
        return loaded;
    }

    private static String выбрать(String сверху, String изФайла, String по_умолчанию) {
        if (сверху != null && !сверху.isBlank()) {
            return сверху.trim();
        }
        if (изФайла != null && !изФайла.isBlank()) {
            return изФайла.trim();
        }
        return по_умолчанию;
    }

    public boolean настроен() {
        if (this.url == null || this.url.isBlank() || this.model == null || this.model.isBlank()) {
            return false;
        }
        if (this.apiKey != null && !this.apiKey.isBlank()) {
            return true;
        }
        try {
            String хост = URI.create(this.url).getHost();
            return хост != null && (хост.equals("localhost") || хост.equals("127.0.0.1") || хост.equals("::1"));
        }
        catch (RuntimeException беда) {
            return false;
        }
    }

    public void save() {
        Path path = Settings.file();
        try {
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            Path tmp = path.resolveSibling(String.valueOf(path.getFileName()) + ".tmp");
            Files.writeString(tmp, (CharSequence)GSON.toJson((Object)this), StandardCharsets.UTF_8, new OpenOption[0]);
            try {
                Files.move(tmp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
            }
            McFriend.LOGGER.info("Настройки записаны: {}", path);
        }
        catch (IOException e) {
            McFriend.LOGGER.warn("Не смог записать настройки: {}", e.getMessage());
        }
    }

    public int idleStandMinTicks() {
        return Settings.ticks(this.idleStandMinSeconds, 1.0, 120.0);
    }

    public int idleStandMaxTicks() {
        return Math.max(this.idleStandMinTicks(), Settings.ticks(this.idleStandMaxSeconds, 1.0, 120.0));
    }

    public double idleStandAgainChance() {
        return Settings.share(this.idleStandAgainChance);
    }

    public double idleShortWalkChance() {
        return Settings.share(this.idleShortWalkChance);
    }

    public int idleLookAroundMinTicks() {
        return Settings.ticks(this.idleLookAroundMinSeconds, 0.25, 30.0);
    }

    public int idleLookAroundMaxTicks() {
        return Math.max(this.idleLookAroundMinTicks(), Settings.ticks(this.idleLookAroundMaxSeconds, 0.25, 30.0));
    }

    public double idleStepAsideChance() {
        return Settings.share(this.idleStepAsideChance);
    }

    private static int ticks(double seconds, double least, double most) {
        return (int)Math.round(Math.max(least, Math.min(most, seconds)) * 20.0);
    }

    private static double share(double raw) {
        return Math.max(0.0, Math.min(1.0, raw));
    }
}

