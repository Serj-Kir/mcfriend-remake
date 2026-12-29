package net.donila.friend.client;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;

public final class Tess {
    private Tess() {
    }

    public static BufferBuilder begin(Tessellator tessellator, VertexFormat.DrawMode mode, VertexFormat format) {
        BufferBuilder bb = tessellator.getBuffer();
        bb.begin(mode, format);
        return bb;
    }
}
