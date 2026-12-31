package com.zacmods.armorbrackets.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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
	@Inject(method = "isWearingSafeArmor", at = @At("RETURN"), cancellable = true)
	private static void armorbrackets$countGoldInsideBrackets(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
		// Plain Mixin rather than MixinExtras, which Forge does not always ship.
		if (!cir.getReturnValue() && BracketLogic.hasPiglinSafeArmorInBracket(entity)) {
			cir.setReturnValue(true);
		}
	}
}
