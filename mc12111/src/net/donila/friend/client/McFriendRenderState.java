package net.donila.friend.client;

import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.LivingEntity;

public final class McFriendRenderState extends PlayerEntityRenderState {
    public LivingEntity entity;
    public float partialTick;
    public boolean boryaShowing;
    public float boryaVeinScale;
}
