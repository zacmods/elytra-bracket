package com.zacmods.armorbrackets.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;

import com.zacmods.armorbrackets.BracketLogic;

/**
 * Piglins count a golden piece fitted inside a worn bracket, as if it were worn directly.
 *
 * <p>Optional mixin: if a future update renames this method, the game still starts and only
 * gold inside brackets stops counting.
 */
@Mixin(PiglinAi.class)
public abstract class PiglinAiMixin {
	@ModifyReturnValue(method = "isWearingSafeArmor", at = @At("RETURN"), require = 1)
	private static boolean armorbrackets$countGoldInsideBrackets(boolean safe, LivingEntity entity) {
		return safe || BracketLogic.hasPiglinSafeArmorInBracket(entity);
	}
}
