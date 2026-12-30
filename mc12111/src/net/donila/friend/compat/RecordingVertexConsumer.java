package net.donila.friend.compat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;

/**
 * Records VertexConsumer calls so legacy immediate-style renderers can be
 * replayed through OrderedRenderCommandQueue.submitCustom.
 */
public final class RecordingVertexConsumer implements VertexConsumer {
    private enum Kind { VERTEX_ENTRY, VERTEX_RAW, COLOR4, COLOR1, TEXTURE, OVERLAY, LIGHT, NORMAL_ENTRY, NORMAL_RAW, LINE_WIDTH }

    private record Op(Kind kind, float a, float b, float c, float d) {
    }

    private final List<Op> ops = new ArrayList<>();

    @Override
    public VertexConsumer vertex(float x, float y, float z) {
        ops.add(new Op(Kind.VERTEX_RAW, x, y, z, 0));
        return this;
    }

    @Override
    public VertexConsumer vertex(MatrixStack.Entry entry, float x, float y, float z) {
        ops.add(new Op(Kind.VERTEX_ENTRY, x, y, z, 0));
        return this;
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        ops.add(new Op(Kind.COLOR4, red, green, blue, alpha));
        return this;
    }

    @Override
    public VertexConsumer color(int argb) {
        ops.add(new Op(Kind.COLOR1, argb, 0, 0, 0));
        return this;
    }

    @Override
    public VertexConsumer texture(float u, float v) {
        ops.add(new Op(Kind.TEXTURE, u, v, 0, 0));
        return this;
    }

    @Override
    public VertexConsumer overlay(int u, int v) {
        ops.add(new Op(Kind.OVERLAY, u, v, 0, 0));
        return this;
    }

    @Override
    public VertexConsumer light(int u, int v) {
        ops.add(new Op(Kind.LIGHT, u, v, 0, 0));
        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        ops.add(new Op(Kind.NORMAL_RAW, x, y, z, 0));
        return this;
    }

    @Override
    public VertexConsumer normal(MatrixStack.Entry entry, float x, float y, float z) {
        ops.add(new Op(Kind.NORMAL_ENTRY, x, y, z, 0));
        return this;
    }

    @Override
    public VertexConsumer lineWidth(float width) {
        ops.add(new Op(Kind.LINE_WIDTH, width, 0, 0, 0));
        return this;
    }

    public void replay(MatrixStack.Entry entry, VertexConsumer consumer) {
        for (Op op : ops) {
            switch (op.kind) {
                case VERTEX_ENTRY -> consumer.vertex(entry, op.a, op.b, op.c);
                case VERTEX_RAW -> consumer.vertex(op.a, op.b, op.c);
                case COLOR4 -> consumer.color((int)op.a, (int)op.b, (int)op.c, (int)op.d);
                case COLOR1 -> consumer.color((int)op.a);
                case TEXTURE -> consumer.texture(op.a, op.b);
                case OVERLAY -> consumer.overlay((int)op.a, (int)op.b);
                case LIGHT -> consumer.light((int)op.a, (int)op.b);
                case NORMAL_ENTRY -> consumer.normal(entry, op.a, op.b, op.c);
                case NORMAL_RAW -> consumer.normal(op.a, op.b, op.c);
                case LINE_WIDTH -> consumer.lineWidth(op.a);
            }
        }
    }
}
