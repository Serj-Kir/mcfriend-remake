/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.debug.BoxReport;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

@Environment(value=EnvType.CLIENT)
public final class BoxRenderer {
    private static final float[] EDGE = new float[]{1.0f, 0.82f, 0.15f};
    private static final float[] FIRST = new float[]{0.35f, 0.85f, 1.0f};
    private static final float[] SECOND = new float[]{1.0f, 0.45f, 0.35f};
    private static final double FAR = 192.0;
    private static BoxReport shown = BoxReport.none();

    private BoxRenderer() {
    }

    public static void accept(BoxReport report) {
        shown = report;
    }

    public static void forget() {
        shown = BoxReport.none();
    }

    public static void render(WorldRenderContext context) {
        Box whole;
        BoxReport box = shown;
        if (!box.hasA() && !box.hasB()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        MatrixStack stack = context.matrices();
        if (client.world == null || stack == null) {
            return;
        }
        Vec3d camera = context.worldState().cameraRenderState.entityPos;
        VertexConsumerProvider consumers = context.consumers();
        stack.push();
        stack.translate(-camera.x, -camera.y, -camera.z);
        if (box.hasA() && box.hasB() && (whole = BoxRenderer.whole(box.a(), box.b())).getCenter().distanceTo(camera) < 192.0) {
            net.donila.friend.compat.ClientCompat.drawBox(stack, consumers, whole.contract(0.01), EDGE[0], EDGE[1], EDGE[2], 0.06f);
        }
        if (box.hasA()) {
            net.donila.friend.compat.ClientCompat.drawBox(stack, consumers, new Box(box.a()).expand(0.01), FIRST[0], FIRST[1], FIRST[2], 0.55f);
        }
        if (box.hasB()) {
            net.donila.friend.compat.ClientCompat.drawBox(stack, consumers, new Box(box.b()).expand(0.01), SECOND[0], SECOND[1], SECOND[2], 0.55f);
        }
        if (box.hasA() && box.hasB()) {
            net.donila.friend.compat.ClientCompat.drawBox(stack, consumers, BoxRenderer.whole(box.a(), box.b()), EDGE[0], EDGE[1], EDGE[2], 1.0f);
        }
        stack.pop();
        if (consumers instanceof VertexConsumerProvider.Immediate immediate) {
            immediate.draw(net.minecraft.client.render.RenderLayers.lines());
        }
    }

    private static Box whole(BlockPos a, BlockPos b) {
        return new Box((double)Math.min(a.getX(), b.getX()), (double)Math.min(a.getY(), b.getY()), (double)Math.min(a.getZ(), b.getZ()), (double)Math.max(a.getX(), b.getX()) + 1.0, (double)Math.max(a.getY(), b.getY()) + 1.0, (double)Math.max(a.getZ(), b.getZ()) + 1.0);
    }
}
