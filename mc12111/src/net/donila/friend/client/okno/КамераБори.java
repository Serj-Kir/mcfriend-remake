package net.donila.friend.client.okno;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;

/**
 * 1.21.11 compatibility stub for the old custom-shader world camera.
 *
 * The original 1.21.1 implementation built chunk meshes into static
 * VertexBuffers and rendered them through a custom core shader and off-screen
 * framebuffers. The 1.21.11 renderer replaced that pipeline with
 * RenderPipeline/GpuDevice/RenderPass, so this port falls back to the
 * InventoryScreen entity preview already used by ОкноБориScreen when the
 * camera is unavailable.
 */
@Environment(value=EnvType.CLIENT)
public final class КамераБори {
    private КамераБори() {
    }

    static boolean можно() {
        return false;
    }

    static void взять() {
    }

    static void тянуть(double поШирине, double поВысоте) {
    }

    static void отпустить() {
    }

    static void закрыть() {
    }

    static void рисовать(DrawContext g, LivingEntity кого, int x1, int y1, int x2, int y2, float доля) {
        // The screen falls back to InventoryScreen.drawEntity when можно() is false.
    }
}
