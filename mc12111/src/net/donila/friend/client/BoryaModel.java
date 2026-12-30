/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import java.util.List;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.EntityPose;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;

@Environment(value=EnvType.CLIENT)
final class BoryaModel
extends PlayerEntityModel {
    BoryaModel(ModelPart корень) {
        super(корень, true);
    }

    @Override
    public void setAngles(PlayerEntityRenderState state) {
        super.setAngles(state);
        if (!(state instanceof McFriendRenderState s) || !(s.entity instanceof WalkerEntity who)) {
            return;
        }
        if (who.isInPose(EntityPose.SLEEPING)) {
            for (ModelPart часть : List.of(this.rightArm, this.leftArm, this.rightLeg, this.leftLeg)) {
                часть.pitch = 0.0f;
                часть.yaw = 0.0f;
                часть.roll = 0.0f;
            }
            return;
        }
        ItemStack hand = who.getOffHandStack();
        if (s.boryaShowing || hand.isIn(ItemTags.FLOWERS) || hand.isIn(ItemTags.FISHES) || hand.isIn(ItemTags.SWORDS) || hand.isIn(ItemTags.AXES)) {
            this.leftArm.pitch = -0.8f;
            this.leftArm.yaw = 0.0f;
            this.leftArm.roll = 0.0f;
        }
        BoryaAnim.применить(this, who, state.age, s.partialTick, state.limbSwingAnimationProgress, state.limbSwingAmplitude);
    }
}
