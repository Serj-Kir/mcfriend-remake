/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Sounds;
import net.donila.friend.talk.Speaks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;

@Environment(value=EnvType.CLIENT)
public final class Bubbles {
    private static final float ВЫШЕ = 0.5f;
    private static final double ДАЛЕКО = 24.0;
    private static final double СЛЫШНО = 32.0;
    private static final int ШИРИНА = 140;
    private static final int СТРОК = 3;
    private static final int ФОН = Integer.MIN_VALUE;
    private static final int БЕЛЫЙ = -1;
    private static final int ПУСТО = 0;
    private static final int ЯРКО = 0xF000F0;
    private static final Map<Integer, Integer> СКАЗАННОЕ = new HashMap<Integer, Integer>();

    private Bubbles() {
    }

    public static void draw(Entity who, MatrixStack pose, OrderedRenderCommandQueue queue, int light,
            CameraRenderState cameraState) {
        if (!(who instanceof Speaks говорящий) || who.isInvisible()) {
            return;
        }
        MinecraftClient игра = MinecraftClient.getInstance();
        if (игра.player != null && who instanceof BoryaEntity && !((BoryaEntity)who).мой(игра.player)) {
            return;
        }
        Bubble облако = говорящий.bubble();
        String текст = облако.текст();
        if (текст == null || текст.isEmpty()) {
            return;
        }
        EntityRenderManager рисует = игра.getEntityRenderDispatcher();
        if (рисует.getSquaredDistanceToCamera(who) > 576.0) {
            return;
        }
        TextRenderer шрифт = игра.textRenderer;
        List<OrderedText> строки = шрифт.wrapLines(Text.literal(текст), 140);
        if (строки.isEmpty()) {
            return;
        }
        int всего = Math.min(3, строки.size());
        pose.push();
        pose.translate(0.0f, who.getHeight() + 0.5f, 0.0f);
        if (cameraState != null) {
            pose.multiply(cameraState.orientation);
        }
        pose.scale(0.025f, -0.025f, 0.025f);
        int высота = всего * 9;
        for (int i = 0; i < всего; ++i) {
            OrderedText строка = строки.get(i);
            float слева = (float)(-шрифт.getWidth(строка)) / 2.0f;
            float сверху = i * 9 - высота;
            queue.submitText(pose, слева, сверху, строка, false,
                TextRenderer.TextLayerType.NORMAL, light, 0, Integer.MIN_VALUE, 0);
            queue.submitText(pose, слева, сверху, строка, true,
                TextRenderer.TextLayerType.NORMAL, light, -1, 0, 0);
        }
        pose.pop();
    }

    public static void слушать(MinecraftClient игра) {
        if (игра.player == null || игра.world == null) {
            return;
        }
        // Раньше перебирались ВСЕ загруженные сущности мира каждый клиентский
        // тик. Достаточно тех, кто в радиусе слышимости вокруг игрока.
        // Карту пересобираем из сейчас видимых: раньше в неё только клали,
        // она росла всю жизнь JVM, а после смены мира старый id мог совпасть
        // с новым говорящим и глушил его звук.
        java.util.Map<Integer, Integer> сейчас = new java.util.HashMap<Integer, Integer>();
        for (Entity рядом : игра.world.getOtherEntities(игра.player, игра.player.getBoundingBox().expand(32.0))) {
            if (!(рядом instanceof Speaks)) continue;
            if (рядом instanceof BoryaEntity && !((BoryaEntity)рядом).мой(игра.player)) continue;
            Speaks говорит = (Speaks)рядом;
            if (рядом.squaredDistanceTo((Entity)игра.player) > 1024.0) continue;
            Bubble облако = говорит.bubble();
            int номер = облако.номер();
            Integer было = СКАЗАННОЕ.get(рядом.getId());
            сейчас.put(рядом.getId(), номер);
            if (было == null || было == номер || облако.текст().isEmpty() && !"мурчит".equals(облако.настроение())) continue;
            Sounds.мяу(рядом, облако.настроение());
        }
        СКАЗАННОЕ.clear();
        СКАЗАННОЕ.putAll(сейчас);
    }
}

