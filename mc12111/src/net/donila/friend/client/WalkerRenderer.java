/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

@Environment(value=EnvType.CLIENT)
public class WalkerRenderer<M extends PlayerEntityModel>
extends BipedEntityRenderer<WalkerEntity, PlayerEntityRenderState, M> {
    private static final Identifier TEXTURE = Identifier.ofVanilla((String)"textures/entity/player/slim/alex.png");
    private final Identifier skin;

    public WalkerRenderer(EntityRendererFactory.Context context) {
        this(context, TEXTURE);
    }

    protected WalkerRenderer(EntityRendererFactory.Context context, Identifier skin) {
        this(context, skin, (M)new PlayerEntityModel(context.getPart(net.donila.friend.compat.ClientCompat.playerSlimLayer()), true));
    }

    protected WalkerRenderer(EntityRendererFactory.Context context, Identifier skin, M модель) {
        super(context, модель, 0.5f);
        this.skin = skin;
    }

    public Identifier getTexture(PlayerEntityRenderState state) {
        return this.skin;
    }

    @Override
    public PlayerEntityRenderState createRenderState() {
        return new McFriendRenderState();
    }

    @Override
    public void updateRenderState(WalkerEntity entity, PlayerEntityRenderState state, float tickProgress) {
        super.updateRenderState(entity, state, tickProgress);
        if (state instanceof McFriendRenderState s) {
            s.entity = entity;
            s.partialTick = tickProgress;
            if (entity instanceof BoryaEntity b) {
                s.boryaShowing = b.показывает();
                s.boryaVeinScale = b.венаМасштаб();
            }
        }
    }

    @Override
    protected BipedEntityModel.ArmPose getArmPose(WalkerEntity entity, Arm arm) {
        ItemStack stack = entity.getStackInArm(arm);
        boolean main = arm == entity.getMainArm();
        Hand hand = main ? Hand.MAIN_HAND : Hand.OFF_HAND;
        if (entity.isUsingItem() && entity.getActiveHand() == hand) {
            if (stack.isOf(Items.BOW)) {
                return BipedEntityModel.ArmPose.BOW_AND_ARROW;
            }
            if (stack.isOf(Items.SHIELD)) {
                return BipedEntityModel.ArmPose.BLOCK;
            }
        }
        return super.getArmPose(entity, arm);
    }

    @Override
    protected void setupTransforms(PlayerEntityRenderState state, MatrixStack stack, float bodyYaw, float baseHeight) {
        float swim = state.leaningPitch;
        super.setupTransforms(state, stack, bodyYaw, baseHeight);
        if (swim <= 0.0f) {
            return;
        }
        float lie = state.touchingWater ? -90.0f - state.pitch : -90.0f;
        stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.lerp(swim, 0.0f, lie)));
        if (state.isSwimming) {
            stack.translate(0.0f, -1.0f, 0.3f);
        }
    }
}
