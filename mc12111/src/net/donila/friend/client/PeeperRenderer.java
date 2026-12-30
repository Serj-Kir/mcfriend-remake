/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.donila.friend.face.Peeper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.util.Identifier;

@Environment(value=EnvType.CLIENT)
public class PeeperRenderer
extends BipedEntityRenderer<Peeper, PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier SKIN = McFriend.id("textures/entity/borya2.png");

    public PeeperRenderer(EntityRendererFactory.Context context) {
        super(context, new PlayerEntityModel(context.getPart(net.donila.friend.compat.ClientCompat.playerSlimLayer()), true), 0.5f);
        this.addFeature(new FaceLayer<>(this));
    }

    public Identifier getTexture(PlayerEntityRenderState state) {
        return SKIN;
    }

    @Override
    public PlayerEntityRenderState createRenderState() {
        return new McFriendRenderState();
    }

    @Override
    public void updateRenderState(Peeper entity, PlayerEntityRenderState state, float tickProgress) {
        super.updateRenderState(entity, state, tickProgress);
        if (state instanceof McFriendRenderState s) {
            s.entity = entity;
            s.partialTick = tickProgress;
        }
    }
}
