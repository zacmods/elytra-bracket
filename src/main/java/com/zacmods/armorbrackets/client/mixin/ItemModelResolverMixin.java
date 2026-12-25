package com.zacmods.armorbrackets.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.zacmods.armorbrackets.BracketLogic;
import com.zacmods.armorbrackets.client.ShrinkableLayer;

/**
 * Draws the real armor piece (with its trim, dye and glint) shrunk down inside the bracket's
 * frame on the item icon.
 *
 * <p>Optional: if this stops applying after a Minecraft update, the bracket falls back to its
 * plain "filled" texture.
 */
@Mixin(ItemModelResolver.class)
public abstract class ItemModelResolverMixin {
	@Inject(method = "appendItemLayers", at = @At("TAIL"))
	private void armorbrackets$drawArmorInFrame(ItemStackRenderState output, ItemStack item, ItemDisplayContext displayContext,
			Level level, LivingEntity owner, int seed, CallbackInfo ci) {
		if (!BracketLogic.hasArmor(item) || !((Object) output instanceof ItemStackRenderStateAccessor outputAccess)) {
			return;
		}

		ItemStack armor = BracketLogic.getArmor(item);
		int firstNewLayer = outputAccess.armorbrackets$getActiveLayerCount();

		((ItemModelResolver) (Object) this).appendItemLayers(output, armor, displayContext, level, owner, seed);

		int endLayer = outputAccess.armorbrackets$getActiveLayerCount();
		LayerRenderState[] layers = outputAccess.armorbrackets$getLayers();

		for (int i = firstNewLayer; i < endLayer && i < layers.length; i++) {
			if ((Object) layers[i] instanceof ShrinkableLayer shrinkable) {
				shrinkable.armorbrackets$setShrunk(true);
			}
		}
	}
}
