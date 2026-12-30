/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.EquipmentModelData;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

@Environment(value=EnvType.CLIENT)
public class BoryaRenderer
extends WalkerRenderer<BoryaModel> {
    private static final Identifier SKIN = McFriend.id("textures/entity/borya2.png");

    public BoryaRenderer(EntityRendererFactory.Context context) {
        super(context, SKIN, new BoryaModel(context.getPart(net.donila.friend.compat.ClientCompat.playerSlimLayer())));
        this.addFeature(new FaceLayer<>(this));
        this.addFeature(new ArmorFeatureRenderer<>(
            this,
            EquipmentModelData.mapToEntityModel(EntityModelLayers.PLAYER_SLIM, context.getEntityModels(),
                root -> new PlayerEntityModel(root, true)),
            context.getEquipmentRenderer()));
    }

    @Override
    public Vec3d getPositionOffset(PlayerEntityRenderState state) {
        return state.isInSneakingPose ? new Vec3d(0.0, -0.125, 0.0) : super.getPositionOffset(state);
    }

    @Override
    public void render(PlayerEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue,
            CameraRenderState cameraState) {
        super.render(state, matrices, queue, cameraState);
        if (BubbleHud.надГоловой() && state instanceof McFriendRenderState s && s.entity != null) {
            Bubbles.draw((Entity)s.entity, matrices, queue, state.light, cameraState);
        }
    }
}
