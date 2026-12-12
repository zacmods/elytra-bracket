package com.zacmods.elytrabracket.client.mixin;

import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;

@Mixin(LayerRenderState.class)
public interface LayerRenderStateAccessor {
	@Accessor("localTransform")
	Matrix4f elytrabracket$getLocalTransform();
}
