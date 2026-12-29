/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.McFriend;

public final class Язык {
    private static final Gson GSON = new Gson();
    private static volatile String код = "ru_ru";
    private static volatile Map<String, String> словарь;

    private Язык() {
    }

    public static synchronized void установить(String язык) {
        if (язык == null || язык.isBlank()) {
            return;
        }
        String новый = язык.trim().toLowerCase(Locale.ROOT);
        if (!новый.equals(код)) {
            код = новый;
            McFriend.LOGGER.info("Боря: язык интерфейса — {}", новый);
        }
    }

    public static String код() {
        return код;
    }

    public static boolean английский() {
        return код.startsWith("en");
    }

    public static String т(String русский) {
        if (русский == null || русский.isEmpty() || !Язык.английский()) {
            return русский;
        }
        Map<String, String> карта = Язык.словарь();
        String перевод = карта.get(русский);
        return перевод == null || перевод.isEmpty() ? русский : перевод;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static Map<String, String> словарь() {
        Map<String, String> готовый = словарь;
        if (готовый != null) {
            return готовый;
        }
        Class<Язык> clazz = Язык.class;
        synchronized (Язык.class) {
            готовый = словарь;
            if (готовый != null) {
                // ** MonitorExit[var1_1] (shouldn't be in output)
                return готовый;
            }
            HashMap новый = new HashMap();
            try (InputStream in = Язык.class.getResourceAsStream("/assets/mcfriend/lang/ui_en.json");){
                if (in == null) {
                    McFriend.LOGGER.warn("Боря: ui_en.json не найден — остаются русские подписи");
                    Map<String, String> map = словарь = Collections.emptyMap();
                    // ** MonitorExit[var1_1] (shouldn't be in output)
                    return map;
                }
                Map прочитанный = (Map)GSON.fromJson((Reader)new InputStreamReader(in, StandardCharsets.UTF_8), new TypeToken<Map<String, String>>(){}.getType());
                if (прочитанный != null) {
                    новый.putAll(прочитанный);
                }
            }
            catch (Exception беда) {
                McFriend.LOGGER.warn("Боря: ui_en.json не прочитался — {}", беда.toString());
                словарь = Collections.emptyMap();
                // ** MonitorExit[var1_1] (shouldn't be in output)
                return словарь;
            }
            словарь = Collections.unmodifiableMap(новый);
            // ** MonitorExit[var1_1] (shouldn't be in output)
            return словарь;
        }
    }
}

