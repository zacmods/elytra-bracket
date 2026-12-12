package com.zacmods.elytrabracket.client.mixin;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.zacmods.elytrabracket.BracketLogic;

/**
 * Draws the real chestplate (with its trim, dye and glint) shrunk down inside the bracket's
 * frame on the item icon.
 *
 * <p>Optional: if this stops applying after a Minecraft update, the bracket falls back to its
 * plain "filled" texture.
 */
@Mixin(ItemModelResolver.class)
public abstract class ItemModelResolverMixin {
	/** The chestplate fills the 8x8 pixel window in the middle of the 16x16 frame. */
	private static final float ELYTRABRACKET_SCALE = 8.0F / 16.0F;
	/** Nudge toward the viewer so the chestplate sits in front of the frame. */
	private static final float ELYTRABRACKET_Z_NUDGE = 1.0F / 16.0F;

	@Inject(method = "appendItemLayers", at = @At("TAIL"))
	private void elytrabracket$drawChestplateInFrame(ItemStackRenderState output, ItemStack item, ItemDisplayContext displayContext,
			@Nullable Level level, @Nullable ItemOwner owner, int seed, CallbackInfo ci) {
		if (!BracketLogic.hasChestplate(item) || !((Object) output instanceof ItemStackRenderStateAccessor outputAccess)) {
			return;
		}

		ItemStack chestplate = BracketLogic.getChestplate(item);
		int firstNewLayer = outputAccess.elytrabracket$getActiveLayerCount();

		((ItemModelResolver) (Object) this).appendItemLayers(output, chestplate, displayContext, level, owner, seed);

		int endLayer = outputAccess.elytrabracket$getActiveLayerCount();
		LayerRenderState[] layers = outputAccess.elytrabracket$getLayers();

		for (int i = firstNewLayer; i < endLayer && i < layers.length; i++) {
			if ((Object) layers[i] instanceof LayerRenderStateAccessor layerAccess) {
				// Shrink around the centre of the icon.
				layerAccess.elytrabracket$getLocalTransform()
						.translation(0.5F, 0.5F, 0.5F + ELYTRABRACKET_Z_NUDGE)
						.scale(ELYTRABRACKET_SCALE)
						.translate(-0.5F, -0.5F, -0.5F);
			}
		}
	}
}
