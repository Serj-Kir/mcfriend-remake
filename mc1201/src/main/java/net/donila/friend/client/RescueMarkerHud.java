/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.donila.friend.net.RescueMarkers;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

@Environment(value=EnvType.CLIENT)
public final class RescueMarkerHud {
    private static ClientPlayerEntity sessionPlayer;
    private static ClientWorld sessionWorld;
    private static List<RescueMarkers.Marker> markers;
    private static List<Projected> projected;
    private static int ttl;

    private RescueMarkerHud() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(RescueMarkers.TYPE, (packet, player, responseSender) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            ClientPlayerEntity игрок = client.player;
            ClientWorld мир = client.world;
            client.execute(() -> {
                if (игрок == null || мир == null || client.player != игрок || client.world != мир || !packet.dimension().equals(client.world.getRegistryKey().getValue())) {
                    return;
                }
                sessionPlayer = игрок;
                sessionWorld = мир;
                markers = packet.markers();
                projected = List.of();
                ttl = 40;
            });
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> RescueMarkerHud.clear());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!RescueMarkerHud.live(client) || --ttl <= 0) {
                RescueMarkerHud.clear();
            }
        });
        WorldRenderEvents.AFTER_ENTITIES.register(RescueMarkerHud::project);
        HudRenderCallback.EVENT.register((draw, tick) -> RescueMarkerHud.render(draw));
    }

    private static boolean live(MinecraftClient client) {
        return sessionPlayer != null && ttl > 0 && client.player == sessionPlayer && client.world == sessionWorld;
    }

    private static void clear() {
        sessionPlayer = null;
        sessionWorld = null;
        markers = List.of();
        projected = List.of();
        ttl = 0;
    }

    private static void project(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        projected = List.of();
        if (!RescueMarkerHud.live(client) || context.world() != client.world || markers.isEmpty() || client.options.hudHidden) {
            return;
        }
        Vec3d camera = context.camera().getPos();
        Matrix4f matrix = new Matrix4f((Matrix4fc)context.projectionMatrix()).mul((Matrix4fc)context.matrixStack().peek().getPositionMatrix());
        ArrayList<Projected> result = new ArrayList<Projected>(markers.size());
        for (RescueMarkers.Marker marker : markers) {
            Vec3d point = Vec3d.ofBottomCenter((Vec3i)marker.pos()).add(0.0, marker.faint() ? 0.6 : 1.65, 0.0);
            Vec3d delta = point.subtract(camera);
            Vector4f clip = matrix.transform(new Vector4f((float)delta.x, (float)delta.y, (float)delta.z, 1.0f));
            if (!Float.isFinite(clip.w) || clip.w <= 0.01f) continue;
            float x = clip.x / clip.w;
            float y = clip.y / clip.w;
            if (!Float.isFinite(x) || !Float.isFinite(y) || Math.abs(x) > 1.0f || Math.abs(y) > 1.0f) continue;
            result.add(new Projected(x, y, client.player.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)marker.pos())), marker.faint()));
        }
        projected = result;
    }

    private static void render(DrawContext draw) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!RescueMarkerHud.live(client) || client.options.hudHidden || client.currentScreen != null || projected.isEmpty()) {
            return;
        }
        int w = client.getWindow().getScaledWidth();
        int h = client.getWindow().getScaledHeight();
        TextRenderer font = client.textRenderer;
        String name = Text.translatable((String)"entity.mcfriend.borya").getString();
        for (Projected p : projected) {
            String distance = String.format(Locale.ROOT, "%.1f m", p.distance());
            int half = Math.max(font.getWidth(name), font.getWidth(distance)) / 2 + 3;
            int x = Math.max(half, Math.min(w - half, Math.round((p.x() + 1.0f) * (float)w / 2.0f)));
            int y = Math.max(3, Math.min(h - 32, Math.round((1.0f - p.y()) * (float)h / 2.0f) - 10));
            int accent = p.faint() ? -1747113 : -734899;
            for (int dy = -6; dy <= 6; ++dy) {
                int radius = 6 - Math.abs(dy);
                draw.fill(x - radius, y + 6 + dy, x + radius + 1, y + 7 + dy, -317385446);
                if (radius <= 0) continue;
                draw.fill(x - radius + 1, y + 6 + dy, x + radius, y + 7 + dy, accent);
            }
            draw.fill(x, y + 3, x + 1, y + 7, -14671834);
            draw.fill(x, y + 8, x + 1, y + 9, -14671834);
            draw.fill(x - half, y + 14, x + half + 1, y + 34, -1341124587);
            draw.drawText(font, name, x - font.getWidth(name) / 2, y + 15, -1, true);
            draw.drawText(font, distance, x - font.getWidth(distance) / 2, y + 25, -1710619, true);
        }
    }

    static {
        markers = List.of();
        projected = List.of();
    }

    private record Projected(float x, float y, double distance, boolean faint) {
    }
}

