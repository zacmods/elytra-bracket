package com.zacmods.armorbrackets.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;

import com.zacmods.armorbrackets.client.ShrinkableLayer;

/**
 * 1.21.4's item layers have no transform of their own (the whole item uses its first layer's
 * display transform), so the armor's layers are shrunk here, around the middle of the icon,
 * while they draw.
 */
@Mixin(LayerRenderState.class)
public abstract class LayerRenderStateMixin implements ShrinkableLayer {
	/** The armor fills the 8x8 pixel window in the middle of the 16x16 frame. */
	@Unique
	private static final float ARMORBRACKETS_SCALE = 8.0F / 16.0F;
	/** Nudge toward the viewer so the armor sits in front of the frame. */
	@Unique
	private static final float ARMORBRACKETS_Z_NUDGE = 1.0F / 16.0F;

	@Unique
	private boolean armorbrackets$shrunk;

	@Override
	public void armorbrackets$setShrunk(boolean shrunk) {
		this.armorbrackets$shrunk = shrunk;
	}

	@Inject(method = "clear", at = @At("HEAD"))
	private void armorbrackets$clearShrunk(CallbackInfo ci) {
		this.armorbrackets$shrunk = false;
	}

	@Inject(method = "render", at = @At("HEAD"))
	private void armorbrackets$shrinkStart(PoseStack poseStack, MultiBufferSource bufferSource, int light, int overlay, CallbackInfo ci) {
		if (this.armorbrackets$shrunk) {
			poseStack.pushPose();
			// The model is drawn in a 0..1 cube here; scale it around the cube's centre.
			poseStack.translate(0.5F, 0.5F, 0.5F + ARMORBRACKETS_Z_NUDGE);
			poseStack.scale(ARMORBRACKETS_SCALE, ARMORBRACKETS_SCALE, ARMORBRACKETS_SCALE);
			poseStack.translate(-0.5F, -0.5F, -0.5F);
		}
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void armorbrackets$shrinkEnd(PoseStack poseStack, MultiBufferSource bufferSource, int light, int overlay, CallbackInfo ci) {
		if (this.armorbrackets$shrunk) {
			poseStack.popPose();
		}
	}
}
