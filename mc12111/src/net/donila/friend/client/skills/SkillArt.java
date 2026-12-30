/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.donila.friend.McFriend;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

@Environment(value=EnvType.CLIENT)
final class SkillArt
implements AutoCloseable {
    private final List<Identifier> мои = new ArrayList<>();
    private final Map<String, Текстура> текстуры = new HashMap<>();
    private final Map<String, Картинка> картинки = new HashMap<>();
    private static int счётчик;
    private static final double КОС = Math.cos(0.17453292);
    private static final double СИН = Math.sin(0.17453292);

    SkillArt() {
    }

    Картинка картинка(Identifier где) {
        String ключ = где.toString();
        if (this.картинки.containsKey(ключ)) {
            return this.картинки.get(ключ);
        }
        Картинка к = null;
        Optional<Resource> r = MinecraftClient.getInstance().getResourceManager().getResource(где);
        if (r.isPresent()) {
            try (InputStream in = r.get().getInputStream();
                 NativeImage im = NativeImage.read(in)) {
                int w = im.getWidth();
                int h = im.getHeight();
                int[] p = new int[w * h];
                for (int y = 0; y < h; ++y) {
                    for (int x = 0; x < w; ++x) {
                        p[y * w + x] = im.getColorArgb(x, y);
                    }
                }
                к = new Картинка(w, h, p);
            }
            catch (IOException беда) {
                к = null;
            }
        }
        this.картинки.put(ключ, к);
        return к;
    }

    Текстура текстура(String ключ, Картинка к, int крупно, int поле, boolean гладко) {
        Текстура т = this.текстуры.get(ключ);
        if (т == null && к != null) {
            т = this.новая(к, крупно, поле, гладко);
            this.текстуры.put(ключ, т);
        }
        return т;
    }

    Текстура новая(Картинка к, int крупно, int поле, boolean гладко) {
        int w = к.w() * крупно + 2 * поле;
        int h = к.h() * крупно + 2 * поле;
        Identifier id = McFriend.id("skills/dyn/" + (++счётчик));
        NativeImage im = new NativeImage(w, h, true);
        SkillArt.заполнить(im, к, крупно, поле);
        NativeImageBackedTexture tex = new NativeImageBackedTexture(() -> "mcfriend-skill", im);
        MinecraftClient.getInstance().getTextureManager().registerTexture(id, tex);
        this.мои.add(id);
        return new Текстура(id, (float)поле / (float)(к.w() * крупно), w, h);
    }

    private static void заполнить(NativeImage im, Картинка к, int крупно, int поле) {
        int w = im.getWidth();
        int h = im.getHeight();
        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                im.setColorArgb(x, y, 0);
            }
        }
        for (int y = 0; y < к.h(); ++y) {
            for (int x = 0; x < к.w(); ++x) {
                int c = к.p()[y * к.w() + x];
                int a = c >>> 24;
                if (a == 0) {
                    continue;
                }
                for (int j = 0; j < крупно; ++j) {
                    for (int i = 0; i < крупно; ++i) {
                        im.setColorArgb(поле + x * крупно + i, поле + y * крупно + j, c);
                    }
                }
            }
        }
    }

    void залить(Текстура т, Картинка к, int крупно, int поле, boolean гладко) {
        NativeImageBackedTexture tex = SkillArt.текстураКлиента(т.id());
        if (tex == null) {
            return;
        }
        int w = к.w() * крупно + 2 * поле;
        int h = к.h() * крупно + 2 * поле;
        NativeImage im = tex.getImage();
        if (im == null || im.getWidth() != w || im.getHeight() != h) {
            im = new NativeImage(w, h, true);
            tex.setImage(im);
        }
        SkillArt.заполнить(im, к, крупно, поле);
        tex.upload();
    }

    private static NativeImageBackedTexture текстураКлиента(Identifier id) {
        try {
            var tex = MinecraftClient.getInstance().getTextureManager().getTexture(id);
            return tex instanceof NativeImageBackedTexture nativeTex ? nativeTex : null;
        }
        catch (RuntimeException e) {
            return null;
        }
    }

    private static int цвет(float r, float g, float b, float a) {
        int ca = Math.max(0, Math.min(255, Math.round(a * 255.0f)));
        int cr = Math.max(0, Math.min(255, Math.round(r * 255.0f)));
        int cg = Math.max(0, Math.min(255, Math.round(g * 255.0f)));
        int cb = Math.max(0, Math.min(255, Math.round(b * 255.0f)));
        return ca << 24 | cr << 16 | cg << 8 | cb;
    }

    static void квад(DrawContext g, Текстура т, float x0, float y0, float x1, float y1,
            float r, float gcol, float b, float a, boolean сложить) {
        if (g == null || т == null) {
            return;
        }
        float пx = (x1 - x0) * т.поле();
        float пy = (y1 - y0) * т.поле();
        x0 -= пx;
        x1 += пx;
        y0 -= пy;
        y1 += пy;
        int ix = Math.round(Math.min(x0, x1));
        int iy = Math.round(Math.min(y0, y1));
        int iw = Math.max(1, Math.round(Math.abs(x1 - x0)));
        int ih = Math.max(1, Math.round(Math.abs(y1 - y0)));
        g.drawTexture(RenderPipelines.GUI_TEXTURED, т.id(), ix, iy, 0.0f, 0.0f, iw, ih,
            т.w(), т.h(), SkillArt.цвет(r, gcol, b, a));
    }

    static void квадУмножить(DrawContext g, Текстура т, float x0, float y0, float x1, float y1) {
        SkillArt.квад(g, т, x0, y0, x1, y1, 1.0f, 1.0f, 1.0f, 1.0f, false);
    }

    static Картинка тусклее(Картинка к, double k, double серость) {
        int[] p = new int[к.p().length];
        for (int i = 0; i < p.length; ++i) {
            int c = к.p()[i];
            int r = c >> 16 & 0xFF;
            int g = c >> 8 & 0xFF;
            int b = c & 0xFF;
            double m = (double)(r + g + b) / 3.0;
            p[i] = c & 0xFF000000 | (int)(((double)r + (m - (double)r) * серость) * k) << 16 | (int)(((double)g + (m - (double)g) * серость) * k) << 8 | (int)(((double)b + (m - (double)b) * серость) * k);
        }
        return new Картинка(к.w(), к.h(), p);
    }

    static Картинка белая(Картинка к) {
        int[] p = new int[к.p().length];
        for (int i = 0; i < p.length; ++i) {
            p[i] = к.p()[i] & 0xFF000000 | 0xFFFFFF;
        }
        return new Картинка(к.w(), к.h(), p);
    }

    @Override
    public void close() {
        TextureManager менеджер = MinecraftClient.getInstance().getTextureManager();
        for (Identifier id : this.мои) {
            try {
                менеджер.destroyTexture(id);
            }
            catch (RuntimeException ignored) {
            }
        }
        this.мои.clear();
        this.текстуры.clear();
        this.картинки.clear();
    }

    static int[] подготовитьБлеск(Картинка т) {
        int[] out = new int[т.w() * т.h()];
        for (int i = 0; i < out.length; ++i) {
            int c = т.p()[i];
            int r = (int)(Math.pow((double)(c >> 16 & 0xFF) * 0.75, 2.0) / 255.0);
            int g = (int)(Math.pow((double)(c >> 8 & 0xFF) * 0.75, 2.0) / 255.0);
            int b = (int)(Math.pow((double)(c & 0xFF) * 0.75, 2.0) / 255.0);
            out[i] = 0xFF000000 | r << 16 | g << 8 | b;
        }
        return out;
    }

    static void блеск(int[] текстура, int T, boolean[] маска, float[] цвет, long now, int[] out) {
        long l = now * 4L;
        double ox = (double)(-T) * ((double)(l % 110000L) / 110000.0);
        double oy = (double)T * ((double)(l % 30000L) / 30000.0);
        int i = 0;
        for (int j = 0; j < 32; ++j) {
            int k = 0;
            while (k < 32) {
                if (!маска[i]) {
                    out[i] = 0;
                } else {
                    double px = ((double)k + 0.5) / 2.0;
                    double py = ((double)j + 0.5) / 2.0;
                    double u = КОС * px - СИН * py + ox - 0.5;
                    double v = СИН * px + КОС * py + oy - 0.5;
                    int u0 = (int)Math.floor(u);
                    int v0 = (int)Math.floor(v);
                    double fu = u - (double)u0;
                    double fv = v - (double)v0;
                    int x0 = Math.floorMod(u0, T);
                    int y0 = Math.floorMod(v0, T);
                    int x1 = (x0 + 1) % T;
                    int y1 = (y0 + 1) % T;
                    int[] к = new int[3];
                    int c = 0;
                    int сдв = 16;
                    while (c < 3) {
                        double a = текстура[y0 * T + x0] >> сдв & 0xFF;
                        double b1 = текстура[y0 * T + x1] >> сдв & 0xFF;
                        double c1 = текстура[y1 * T + x0] >> сдв & 0xFF;
                        double d1 = текстура[y1 * T + x1] >> сдв & 0xFF;
                        к[c] = SkillArt.байт((a * (1.0 - fu) + b1 * fu) * (1.0 - fv) + (c1 * (1.0 - fu) + d1 * fu) * fv);
                        ++c;
                        сдв -= 8;
                    }
                    if (цвет != null) {
                        double y = (double)(к[0] + к[1] + к[2]) / 3.0;
                        for (int c2 = 0; c2 < 3; ++c2) {
                            к[c2] = SkillArt.байт(y * (double)цвет[c2]);
                        }
                    }
                    out[i] = 0xFF000000 | к[0] << 16 | к[1] << 8 | к[2];
                }
                ++k;
                ++i;
            }
        }
    }

    private static int байт(double v) {
        return (int)Math.max(0.0, Math.min(255.0, Math.rint(v)));
    }

    static Картинка трещины(Картинка значок, Картинка стадия) {
        int w = значок.w();
        int h = значок.h();
        int[] p = new int[w * h];
        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                int c = значок.p()[y * w + x];
                int a = c >>> 24;
                if (a == 0) continue;
                int t = стадия.p()[y * стадия.h() / h * стадия.w() + x * стадия.w() / w];
                double ta = (double)(t >>> 24) / 255.0 * 0.9;
                int r = (int)Math.round((double)(t >> 16 & 0xFF) * ta + (double)(c >> 16 & 0xFF) * (1.0 - ta));
                int g = (int)Math.round((double)(t >> 8 & 0xFF) * ta + (double)(c >> 8 & 0xFF) * (1.0 - ta));
                int b = (int)Math.round((double)(t & 0xFF) * ta + (double)(c & 0xFF) * (1.0 - ta));
                p[y * w + x] = a << 24 | r << 16 | g << 8 | b;
            }
        }
        return new Картинка(w, h, p);
    }

    static Картинка трещиныКруга(Картинка стадия, Картинка медальон) {
        int w = медальон.w();
        int h = медальон.h();
        int[] p = new int[w * h];
        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                int t = стадия.p()[y % стадия.h() * стадия.w() + x % стадия.w()];
                int a = (t >>> 24) * (медальон.p()[y * w + x] >>> 24) / 255;
                if (a == 0) continue;
                int r = Math.min(255, 2 * (t >> 16 & 0xFF));
                int g = Math.min(255, 2 * (t >> 8 & 0xFF));
                int b = Math.min(255, 2 * (t & 0xFF));
                p[y * w + x] = a << 24 | r << 16 | g << 8 | b;
            }
        }
        return new Картинка(w, h, p);
    }

    static Картинка круг(int n) {
        int[] p = new int[n * n];
        double r = (double)n / 2.0;
        for (int y = 0; y < n; ++y) {
            for (int x = 0; x < n; ++x) {
                double d = Math.hypot((double)x + 0.5 - r, (double)y + 0.5 - r);
                double a = Math.max(0.0, Math.min(1.0, r - d + 0.5));
                p[y * n + x] = (int)Math.round(a * 255.0) << 24 | 0xFFFFFF;
            }
        }
        return new Картинка(n, n, p);
    }

    static boolean[] маска32(Картинка к) {
        boolean[] м = new boolean[1024];
        for (int j = 0; j < 32; ++j) {
            for (int k = 0; k < 32; ++k) {
                м[j * 32 + k] = к.p()[j * к.h() / 32 * к.w() + k * к.w() / 32] >>> 24 > 127;
            }
        }
        return м;
    }

    @Environment(value=EnvType.CLIENT)
    record Картинка(int w, int h, int[] p) {
    }

    @Environment(value=EnvType.CLIENT)
    record Текстура(Identifier id, float поле, int w, int h) {
    }
}
