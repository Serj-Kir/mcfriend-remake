package net.donila.friend.compat;

import net.donila.friend.McFriend;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Compatibility helpers for the 1.21.11 client rendering rewrite. */
@Environment(EnvType.CLIENT)
public final class ClientCompat {
    public static final KeyBinding.Category KEY_CATEGORY = KeyBinding.Category.create(McFriend.id("borya"));

    private static float colorR = 1.0f;
    private static float colorG = 1.0f;
    private static float colorB = 1.0f;
    private static float colorA = 1.0f;

    private ClientCompat() {
    }

    public static void setShaderColor(float r, float g, float b, float a) {
        colorR = r;
        colorG = g;
        colorB = b;
        colorA = a;
    }

    public static int tintColor() {
        return tint();
    }

    private static int tint() {
        int a = Math.max(0, Math.min(255, Math.round(colorA * 255.0f)));
        int r = Math.max(0, Math.min(255, Math.round(colorR * 255.0f)));
        int g = Math.max(0, Math.min(255, Math.round(colorG * 255.0f)));
        int b = Math.max(0, Math.min(255, Math.round(colorB * 255.0f)));
        return a << 24 | r << 16 | g << 8 | b;
    }

    /* ---------------- GUI drawing ---------------- */

    public static void draw(DrawContext context) {
        // In 1.21.11 GUI elements are deferred to GuiRenderState automatically.
    }

    public static void draw(DrawContext context, Runnable runnable) {
        runnable.run();
    }

    public static void drawBorder(DrawContext context, int x, int y, int width, int height, int color) {
        context.fill(x, y, x + width, y + 1, color);
        context.fill(x, y + height - 1, x + width, y + height, color);
        context.fill(x, y + 1, x + 1, y + height - 1, color);
        context.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    public static void drawTexture(DrawContext context, Identifier id, int x, int y, int u, int v, int width, int height) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, (float)u, (float)v,
            width, height, 256, 256, tint());
    }

    public static void drawTexture(DrawContext context, Identifier id, int x, int y, float u, float v, int width, int height) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, u, v,
            width, height, 256, 256, tint());
    }

    public static void drawTexture(DrawContext context, Identifier id, int x, int y, int u, int v,
            int width, int height, int textureWidth, int textureHeight) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, (float)u, (float)v,
            width, height, textureWidth, textureHeight, tint());
    }

    public static void drawTexture(DrawContext context, Identifier id, int x, int y, float u, float v,
            int width, int height, int textureWidth, int textureHeight) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, u, v,
            width, height, textureWidth, textureHeight, tint());
    }

    public static void drawTexture(DrawContext context, Identifier id, int x, int y, int u, int v,
            int width, int height, int regionWidth, int regionHeight, int textureWidth, int textureHeight) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, (float)u, (float)v,
            width, height, regionWidth, regionHeight, textureWidth, textureHeight, tint());
    }

    public static void drawTexture(DrawContext context, Identifier id, int x, int y,
            int width, int height, float u, float v, int regionWidth, int regionHeight,
            int textureWidth, int textureHeight) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, u, v,
            width, height, regionWidth, regionHeight, textureWidth, textureHeight, tint());
    }

    public static void drawTexture(DrawContext context, Identifier id, int x, int y, int z,
            float u, float v, int width, int height, int textureWidth, int textureHeight) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, u, v,
            width, height, width, height, textureWidth, textureHeight, tint());
    }

    public static void drawGuiTexture(DrawContext context, Identifier id, int x, int y, int width, int height) {
        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, id, x, y, width, height, tint());
    }

    public static void drawGuiTexture(DrawContext context, Identifier id, int textureWidth, int textureHeight,
            int u, int v, int x, int y, int width, int height) {
        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, id, textureWidth, textureHeight,
            u, v, x, y, width, height, tint());
    }

    public static net.minecraft.client.render.entity.model.EntityModelLayer playerSlimLayer() {
        return new net.minecraft.client.render.entity.model.EntityModelLayer(
            Identifier.ofVanilla("player_slim"), "main");
    }

    /**
     * Draws a normalized UV region (u0..u1, v0..v1) of a texture into a GUI
     * rectangle with an explicit ARGB tint.
     */
    public static void drawRegion(DrawContext context, Identifier id,
            double x0, double y0, double x1, double y1,
            double u0, double v0, double u1, double v1,
            int textureWidth, int textureHeight, int color) {
        if (id == null || x1 <= x0 || y1 <= y0) {
            return;
        }
        int ix = (int)Math.round(Math.min(x0, x1));
        int iy = (int)Math.round(Math.min(y0, y1));
        int iw = Math.max(1, (int)Math.round(Math.abs(x1 - x0)));
        int ih = Math.max(1, (int)Math.round(Math.abs(y1 - y0)));
        float pu = (float)(u0 * (double)textureWidth);
        float pv = (float)(v0 * (double)textureHeight);
        int ru = Math.max(1, (int)Math.round(Math.abs((u1 - u0) * (double)textureWidth)));
        int rv = Math.max(1, (int)Math.round(Math.abs((v1 - v0) * (double)textureHeight)));
        context.drawTexture(RenderPipelines.GUI_TEXTURED, id, ix, iy, pu, pv,
            iw, ih, ru, rv, textureWidth, textureHeight, color);
    }

    public static void drawSprite(DrawContext context, int x, int y, int z, int width, int height, Sprite sprite) {
        context.drawSpriteStretched(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, tint());
    }

    public static void drawSprite(DrawContext context, int x, int y, int z, int width, int height, Sprite sprite,
            float r, float g, float b, float a) {
        int color = Math.max(0, Math.min(255, Math.round(a * 255.0f))) << 24
            | Math.max(0, Math.min(255, Math.round(r * 255.0f))) << 16
            | Math.max(0, Math.min(255, Math.round(g * 255.0f))) << 8
            | Math.max(0, Math.min(255, Math.round(b * 255.0f)));
        context.drawSpriteStretched(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, color);
    }


    public static boolean hasShiftDown() {
        return net.minecraft.client.util.InputUtil.isKeyPressed(
            MinecraftClient.getInstance().getWindow(), net.minecraft.client.util.InputUtil.GLFW_KEY_LEFT_SHIFT);
    }

    public static boolean matchesKey(KeyBinding binding, int keyCode, int scanCode) {
        return binding != null && binding.matchesKey(new net.minecraft.client.input.KeyInput(keyCode, scanCode, 0));
    }

    public static boolean hasControlDown() {
        return net.minecraft.client.util.InputUtil.isKeyPressed(
            MinecraftClient.getInstance().getWindow(), net.minecraft.client.util.InputUtil.GLFW_KEY_LEFT_CONTROL);
    }

    /* ---------------- World debug rendering ---------------- */

    public static void drawBox(MatrixStack stack, VertexConsumerProvider consumers, Box box,
            float r, float g, float b, float a) {
        if (stack == null || consumers == null || box == null) {
            return;
        }
        VertexConsumer vc = consumers.getBuffer(RenderLayers.lines());
        MatrixStack.Entry pose = stack.peek();
        double[][] c = new double[][]{
            {box.minX, box.minY, box.minZ}, {box.maxX, box.minY, box.minZ},
            {box.maxX, box.minY, box.maxZ}, {box.minX, box.minY, box.maxZ},
            {box.minX, box.maxY, box.minZ}, {box.maxX, box.maxY, box.minZ},
            {box.maxX, box.maxY, box.maxZ}, {box.minX, box.maxY, box.maxZ}
        };
        int[][] edges = new int[][]{
            {0, 1}, {1, 2}, {2, 3}, {3, 0},
            {4, 5}, {5, 6}, {6, 7}, {7, 4},
            {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };
        for (int[] e : edges) {
            double[] p = c[e[0]];
            double[] q = c[e[1]];
            double dx = q[0] - p[0];
            double dy = q[1] - p[1];
            double dz = q[2] - p[2];
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len < 1.0E-9) {
                continue;
            }
            float nx = (float)(dx / len);
            float ny = (float)(dy / len);
            float nz = (float)(dz / len);
            vc.vertex(pose, (float)p[0], (float)p[1], (float)p[2])
                .color(r, g, b, a).normal(pose, nx, ny, nz).lineWidth(2.0f);
            vc.vertex(pose, (float)q[0], (float)q[1], (float)q[2])
                .color(r, g, b, a).normal(pose, nx, ny, nz).lineWidth(2.0f);
        }
    }

    public static void drawString(WorldRenderContext context, MatrixStack stack, String text,
            double x, double y, double z, int color) {
        drawString(context, stack, text, x, y, z, color, 0.025f);
    }

    public static void drawString(WorldRenderContext context, MatrixStack stack, String text,
            double x, double y, double z, int color, float scale) {
        if (context == null || stack == null || text == null || text.isEmpty()) {
            return;
        }
        OrderedText ordered = Text.literal(text).asOrderedText();
        stack.push();
        stack.translate(x, y, z);
        stack.scale(-scale, -scale, scale);
        context.commandQueue().submitText(stack, 0.0f, 0.0f, ordered, false,
            net.minecraft.client.font.TextRenderer.TextLayerType.NORMAL, 0xF000F0, color, 0, 0);
        stack.pop();
    }

    public static void drawLine(VertexConsumer vc, MatrixStack.Entry pose, Vec3d from, Vec3d to,
            float r, float g, float b, float a, float width) {
        if (vc == null || pose == null || from == null || to == null) {
            return;
        }
        Vec3d d = to.subtract(from);
        if (d.lengthSquared() < 1.0E-9) {
            return;
        }
        Vec3d n = d.normalize();
        vc.vertex(pose, (float)from.x, (float)from.y, (float)from.z)
            .color(r, g, b, a).normal(pose, (float)n.x, (float)n.y, (float)n.z).lineWidth(width);
        vc.vertex(pose, (float)to.x, (float)to.y, (float)to.z)
            .color(r, g, b, a).normal(pose, (float)n.x, (float)n.y, (float)n.z).lineWidth(width);
    }
}
