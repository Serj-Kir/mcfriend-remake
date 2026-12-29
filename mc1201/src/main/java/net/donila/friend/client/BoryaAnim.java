/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.donila.friend.McFriend;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

@Environment(value=EnvType.CLIENT)
final class BoryaAnim {
    private static final Identifier ФАЙЛ = McFriend.id("animations/borya.animations.json");
    private static final Map<String, Клип> КЛИПЫ = new HashMap<String, Клип>();
    private static boolean загружено;

    private BoryaAnim() {
    }

    static void применить(PlayerEntityModel<?> модель, WalkerEntity кто, float возраст, float доля, float шаг, float размах) {
        Клип покой;
        Клип ходьба;
        Клип плавание;
        if (кто.isSleeping()) {
            return;
        }
        BoryaAnim.загрузить();
        if (КЛИПЫ.isEmpty()) {
            return;
        }
        ItemStack рука = кто.getMainHandStack();
        String особый = null;
        float прогресс = 0.0f;
        if (кто.handSwingProgress > 0.0f && !рука.isEmpty()) {
            if (рука.isIn(ItemTags.SWORDS)) {
                особый = "attack";
                прогресс = кто.handSwingProgress;
            } else if (рука.isIn(ItemTags.PICKAXES) || рука.isIn(ItemTags.AXES) || рука.isIn(ItemTags.SHOVELS)) {
                особый = "mine";
                прогресс = кто.handSwingProgress;
            }
        }
        if (особый != null) {
            Клип клип = КЛИПЫ.get(особый);
            if (клип != null) {
                BoryaAnim.наложить(модель, клип, прогресс * клип.длина(), 1.0f, true);
            }
            return;
        }
        if ((кто.isInSwimmingPose() || кто.isSwimming() || кто.isTouchingWater() && !кто.isOnGround()) && (плавание = КЛИПЫ.get("swim")) != null) {
            BoryaAnim.наложить(модель, плавание, (возраст + доля) / 20.0f, 1.0f, true);
            return;
        }
        float весХодьбы = Math.min(1.0f, размах * 2.2f);
        if (весХодьбы > 0.02f && (ходьба = КЛИПЫ.get("walk")) != null) {
            float фаза = шаг * 0.6662f / ((float)Math.PI * 2);
            фаза -= (float)Math.floor(фаза);
            BoryaAnim.наложить(модель, ходьба, фаза * ходьба.длина(), весХодьбы, true);
        }
        if ((покой = КЛИПЫ.get("idle")) != null) {
            BoryaAnim.наложить(модель, покой, (возраст + доля) / 20.0f, 1.0f - весХодьбы * 0.6f, false);
        }
    }

    private static void наложить(PlayerEntityModel<?> модель, Клип клип, float t, float вес, boolean замена) {
        for (Map.Entry<String, Кость> запись : клип.кости().entrySet()) {
            float[] п;
            float[] в;
            ModelPart часть = BoryaAnim.часть(модель, запись.getKey());
            if (часть == null) continue;
            Кость кость = запись.getValue();
            if (!кость.поворот().isEmpty() && (в = BoryaAnim.значение(кость.поворот(), t, клип.цикл(), клип.длина())) != null) {
                float x = (float)Math.toRadians(-в[0]);
                float y = (float)Math.toRadians(-в[1]);
                float z = (float)Math.toRadians(в[2]);
                if (замена) {
                    часть.pitch += (x - часть.pitch) * вес;
                    часть.yaw += (y - часть.yaw) * вес;
                    часть.roll += (z - часть.roll) * вес;
                } else {
                    часть.pitch += x * вес;
                    часть.yaw += y * вес;
                    часть.roll += z * вес;
                }
            }
            if (кость.смещение().isEmpty() || (п = BoryaAnim.значение(кость.смещение(), t, клип.цикл(), клип.длина())) == null) continue;
            часть.pivotX += п[0] * вес;
            часть.pivotY += п[1] * вес;
            часть.pivotZ += п[2] * вес;
        }
    }

    private static ModelPart часть(PlayerEntityModel<?> модель, String имя) {
        return switch (имя) {
            case "head" -> модель.head;
            case "body" -> модель.body;
            case "rightArm" -> модель.rightArm;
            case "leftArm" -> модель.leftArm;
            case "rightLeg" -> модель.rightLeg;
            case "leftLeg" -> модель.leftLeg;
            default -> null;
        };
    }

    private static float[] значение(List<Кадр> кадры, float t, boolean цикл, float длина) {
        Кадр первый;
        if (кадры.isEmpty()) {
            return null;
        }
        if (цикл && длина > 0.0f && (t %= длина) < 0.0f) {
            t += длина;
        }
        if (t <= (первый = кадры.get(0)).время()) {
            return new float[]{первый.x(), первый.y(), первый.z()};
        }
        for (int i = 1; i < кадры.size(); ++i) {
            Кадр б = кадры.get(i);
            if (t > б.время()) continue;
            Кадр а = кадры.get(i - 1);
            float span = б.время() - а.время();
            float k = span <= 1.0E-5f ? 0.0f : (t - а.время()) / span;
            return new float[]{а.x() + (б.x() - а.x()) * k, а.y() + (б.y() - а.y()) * k, а.z() + (б.z() - а.z()) * k};
        }
        Кадр последний = кадры.get(кадры.size() - 1);
        return new float[]{последний.x(), последний.y(), последний.z()};
    }

    private static void загрузить() {
        if (загружено) {
            return;
        }
        загружено = true;
        MinecraftClient клиент = MinecraftClient.getInstance();
        if (клиент == null) {
            return;
        }
        Optional ресурс = клиент.getResourceManager().getResource(ФАЙЛ);
        if (ресурс.isEmpty()) {
            McFriend.LOGGER.warn("Боря: нет анимаций {}", ФАЙЛ);
            return;
        }
        try (InputStream поток = ((Resource)ресурс.get()).getInputStream();
             InputStreamReader читатель = new InputStreamReader(поток, StandardCharsets.UTF_8);){
            JsonObject корень = JsonParser.parseReader((Reader)читатель).getAsJsonObject();
            JsonObject анимации = корень.getAsJsonObject("animations");
            if (анимации == null) {
                return;
            }
            for (Map.Entry вход : анимации.entrySet()) {
                if (!((JsonElement)вход.getValue()).isJsonObject()) continue;
                String ключ = (String)вход.getKey();
                Клип клип = BoryaAnim.разобрать(((JsonElement)вход.getValue()).getAsJsonObject());
                if (клип == null) continue;
                КЛИПЫ.put(ключ, клип);
                int точка = ключ.lastIndexOf(46);
                if (точка < 0 || точка + 1 >= ключ.length()) continue;
                КЛИПЫ.put(ключ.substring(точка + 1), клип);
            }
            McFriend.LOGGER.info("Боря: загружено анимаций {}", КЛИПЫ.size());
        }
        catch (Exception ошибка) {
            McFriend.LOGGER.warn("Боря: не удалось прочитать анимации", (Throwable)ошибка);
        }
    }

    private static Клип разобрать(JsonObject объект) {
        float длина = объект.has("animation_length") ? объект.get("animation_length").getAsFloat() : 1.0f;
        boolean цикл = объект.has("loop") && объект.get("loop").getAsBoolean();
        JsonObject кости = объект.getAsJsonObject("bones");
        if (кости == null) {
            return null;
        }
        HashMap<String, Кость> карта = new HashMap<String, Кость>();
        for (Map.Entry вход : кости.entrySet()) {
            List<Кадр> сдвиг;
            if (!((JsonElement)вход.getValue()).isJsonObject()) continue;
            JsonObject поворот = ((JsonElement)вход.getValue()).getAsJsonObject();
            JsonElement вращение = поворот.get("rotation");
            JsonElement смещение = поворот.get("position");
            List<Кадр> кадры = вращение == null ? List.of() : BoryaAnim.кадры(вращение);
            List<Кадр> list = сдвиг = смещение == null ? List.of() : BoryaAnim.кадры(смещение);
            if (кадры.isEmpty() && сдвиг.isEmpty()) continue;
            карта.put((String)вход.getKey(), new Кость(кадры, сдвиг));
        }
        return new Клип(длина, цикл, карта);
    }

    private static List<Кадр> кадры(JsonElement элемент) {
        ArrayList<Кадр> кадры = new ArrayList<Кадр>();
        if (элемент.isJsonArray()) {
            float[] в = BoryaAnim.тройка(элемент.getAsJsonArray());
            кадры.add(new Кадр(0.0f, в[0], в[1], в[2]));
        } else if (элемент.isJsonObject()) {
            for (Map.Entry вход : элемент.getAsJsonObject().entrySet()) {
                JsonObject объект;
                float t;
                try {
                    t = Float.parseFloat((String)вход.getKey());
                }
                catch (NumberFormatException ошибка) {
                    continue;
                }
                JsonElement значение = (JsonElement)вход.getValue();
                if (значение.isJsonObject() && (значение = (объект = значение.getAsJsonObject()).has("post") ? объект.get("post") : объект.get("pre")) == null || !значение.isJsonArray()) continue;
                float[] в = BoryaAnim.тройка(значение.getAsJsonArray());
                кадры.add(new Кадр(t, в[0], в[1], в[2]));
            }
        }
        кадры.sort(Comparator.comparingDouble(Кадр::время));
        return кадры;
    }

    private static float[] тройка(JsonArray массив) {
        return new float[]{массив.size() > 0 ? массив.get(0).getAsFloat() : 0.0f, массив.size() > 1 ? массив.get(1).getAsFloat() : 0.0f, массив.size() > 2 ? массив.get(2).getAsFloat() : 0.0f};
    }

    private record Клип(float длина, boolean цикл, Map<String, Кость> кости) {
    }

    private record Кость(List<Кадр> поворот, List<Кадр> смещение) {
    }

    private record Кадр(float время, float x, float y, float z) {
    }
}

