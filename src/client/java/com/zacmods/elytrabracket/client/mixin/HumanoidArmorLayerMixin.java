package com.zacmods.elytrabracket.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.item.ItemStack;

import com.zacmods.elytrabracket.BracketLogic;

/**
 * When the armor layer draws the chest slot and finds a bracket there, it draws the chestplate
 * inside the bracket instead. The wings are drawn separately by the vanilla wings layer, so the
 * player shows both.
 */
@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {
	@ModifyVariable(method = "renderArmorPiece", at = @At("HEAD"), ordinal = 0, argsOnly = true)
	private ItemStack elytrabracket$drawFittedChestplate(ItemStack stack) {
		return BracketLogic.isBracket(stack) ? BracketLogic.getChestplate(stack) : stack;
	}
}
