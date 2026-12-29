package net.donila.friend.client;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Identifier;

/**
 * Совместимость спрайтов GUI 1.21 с 1.20.1: в 1.20.1 нет атласа спрайтов
 * (textures/gui/sprites/...), поэтому спрайт рисуется как отдельная текстура.
 */
public final class Draw {
    private static final Map<Identifier, int[]> РАЗМЕРЫ = new HashMap<>();

    private Draw() {
    }

    public static Identifier текстура(Identifier спрайт) {
        String path = спрайт.getPath();
        if (path.endsWith(".png")) {
            return спрайт;
        }
        return new Identifier(спрайт.getNamespace(), "textures/gui/sprites/" + path + ".png");
    }

    private static int[] размер(Identifier tex) {
        return РАЗМЕРЫ.computeIfAbsent(tex, id -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc == null) {
                return new int[]{16, 16};
            }
            try (InputStream in = mc.getResourceManager().open(id); NativeImage img = NativeImage.read(in)) {
                int w = img.getWidth();
                int h = img.getHeight();
                return new int[]{Math.max(1, w), Math.max(1, h)};
            } catch (IOException | RuntimeException e) {
                return new int[]{16, 16};
            }
        });
    }

    public static void спрайт(DrawContext g, Identifier спрайт, int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) {
            return;
        }
        Identifier tex = текстура(спрайт);
        int[] s = размер(tex);
        g.drawTexture(tex, x, y, w, h, 0.0f, 0.0f, s[0], s[1], s[0], s[1]);
    }

    public static void кусок(DrawContext g, Identifier спрайт, int fw, int fh, int u, int v, int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) {
            return;
        }
        Identifier tex = текстура(спрайт);
        int[] s = размер(tex);
        float kx = (float)s[0] / (float)Math.max(1, fw);
        float ky = (float)s[1] / (float)Math.max(1, fh);
        g.drawTexture(tex, x, y, w, h, (float)u * kx, (float)v * ky, Math.round((float)w * kx), Math.round((float)h * ky), s[0], s[1]);
    }

    public static void часть(DrawContext g, Identifier спрайт, int x, int y, int w, int h, int часть) {
        int п = Math.min(w, Math.max(0, часть));
        if (п <= 0) {
            return;
        }
        Identifier tex = текстура(спрайт);
        int[] s = размер(tex);
        g.drawTexture(tex, x, y, п, h, 0.0f, 0.0f, Math.max(1, Math.round((float)s[0] * (float)п / (float)w)), s[1], s[0], s[1]);
    }
}
