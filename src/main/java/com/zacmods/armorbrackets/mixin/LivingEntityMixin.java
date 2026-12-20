package com.zacmods.armorbrackets.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import com.zacmods.armorbrackets.OneUpHandler;

/**
 * 1-Up Pants count as a Totem of Undying in the vanilla totem check, so a stored life saves the
 * wearer at the same moment a held totem would (and the death sound never plays).
 *
 * <p>Optional mixin: if a future update renames this method, {@code LivingDeathEvent} in
 * {@link OneUpHandler} still saves the wearer.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(method = "checkTotemDeathProtection", at = @At("RETURN"), cancellable = true)
	private void armorbrackets$useStoredLife(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() && OneUpHandler.useStoredLife((LivingEntity) (Object) this, source)) {
			cir.setReturnValue(true);
		}
	}
}
