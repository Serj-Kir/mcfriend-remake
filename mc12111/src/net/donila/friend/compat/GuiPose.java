package net.donila.friend.compat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionfc;

/**
 * Small compatibility wrapper around the 1.21.11 GUI matrix stack so legacy
 * decompiled screen code using push/pop/translate(x, y, z)/scale(x, y, z)
 * keeps working while the actual matrix lives on DrawContext.
 */
@Environment(EnvType.CLIENT)
public final class GuiPose {
    private final Matrix3x2fStack stack;

    public GuiPose(Matrix3x2fStack stack) {
        this.stack = stack;
    }

    public void push() {
        this.stack.pushMatrix();
    }

    public void pop() {
        this.stack.popMatrix();
    }

    public void translate(double x, double y, double z) {
        this.stack.translate((float)x, (float)y);
    }

    public void translate(double x, double y) {
        this.stack.translate((float)x, (float)y);
    }

    public void translate(float x, float y, float z) {
        this.stack.translate(x, y);
    }

    public void translate(float x, float y) {
        this.stack.translate(x, y);
    }

    public void scale(double x, double y, double z) {
        this.stack.scale((float)x, (float)y);
    }

    public void scale(double x, double y) {
        this.stack.scale((float)x, (float)y);
    }

    public void scale(float x, float y, float z) {
        this.stack.scale(x, y);
    }

    public void scale(float x, float y) {
        this.stack.scale(x, y);
    }

    public void multiply(Quaternionfc rotation) {
        if (rotation == null) {
            return;
        }
        float angle = 2.0f * (float)Math.atan2(rotation.z(), rotation.w());
        this.stack.rotate(angle);
    }

    public Matrix3x2fStack stack() {
        return this.stack;
    }
}
