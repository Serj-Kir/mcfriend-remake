/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.entity.FriendEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.util.Identifier;

@Environment(value=EnvType.CLIENT)
public class FriendRenderer
extends BipedEntityRenderer<FriendEntity, PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier TEXTURE = Identifier.ofVanilla((String)"textures/entity/player/wide/steve.png");

    public FriendRenderer(EntityRendererFactory.Context context) {
        super(context, new PlayerEntityModel(context.getPart(EntityModelLayers.PLAYER), false), 0.5f);
    }

    public Identifier getTexture(PlayerEntityRenderState state) {
        return TEXTURE;
    }

    @Override
    public PlayerEntityRenderState createRenderState() {
        return new McFriendRenderState();
    }

    @Override
    public void updateRenderState(FriendEntity entity, PlayerEntityRenderState state, float tickProgress) {
        super.updateRenderState(entity, state, tickProgress);
        if (state instanceof McFriendRenderState s) {
            s.entity = entity;
            s.partialTick = tickProgress;
        }
    }
}
