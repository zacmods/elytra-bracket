package com.zacmods.armorbrackets.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.item.ItemStack;

import com.zacmods.armorbrackets.BracketLogic;

/**
 * When the armor layer draws a slot and finds a bracket there, it draws the armor inside the
 * bracket instead. The Elytra Bracket's wings are drawn separately by the vanilla wings layer,
 * so the player shows both.
 */
@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {
	@ModifyVariable(method = "renderArmorPiece", at = @At("HEAD"), ordinal = 0, argsOnly = true)
	private ItemStack armorbrackets$drawFittedArmor(ItemStack stack) {
		return BracketLogic.isBracket(stack) ? BracketLogic.getArmor(stack) : stack;
	}
}
