package com.zacmods.armorbrackets.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.PowderSnowBlock;

import com.zacmods.armorbrackets.BracketLogic;

/**
 * Snowshoes: lets their wearer stand on powder snow, the way vanilla only allows with leather boots.
 * Sneaking still sinks you in, as with leather boots.
 *
 * <p>Runs on both sides, because the client works out the player's own movement. Required: this is
 * the Snowshoes' whole power, so if an update renames the method the game stops with an error
 * (and the boot test fails) instead of the Snowshoes quietly doing nothing.
 */
@Mixin(PowderSnowBlock.class)
public abstract class PowderSnowBlockMixin {
	@ModifyReturnValue(method = "canEntityWalkOnPowderSnow", at = @At("RETURN"))
	private static boolean armorbrackets$snowshoesWalkOnPowderSnow(boolean canWalk, Entity entity) {
		return canWalk || BracketLogic.wearsSnowshoes(entity);
	}
}
