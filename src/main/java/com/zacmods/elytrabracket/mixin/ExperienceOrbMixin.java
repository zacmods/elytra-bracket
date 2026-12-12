package com.zacmods.elytrabracket.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;

import com.zacmods.elytrabracket.BracketLogic;

/**
 * Mending for the chestplate inside a worn bracket.
 *
 * <p>Vanilla first spends the XP orb on damaged Mending gear as usual (this includes the bracket's
 * own elytra durability when the bracket has Mending). Whatever XP is left over then repairs the
 * fitted chestplate, if the bracket <i>or</i> the chestplate has Mending. So a bracket with Mending
 * repairs the elytra and the chestplate as if they were one item.
 *
 * <p>Optional mixin: if a future update renames this method, the game still starts.
 */
@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {
	@Inject(method = "repairPlayerItems", at = @At("RETURN"), cancellable = true)
	private void elytrabracket$mendFittedChestplate(ServerPlayer player, int amount, CallbackInfoReturnable<Integer> cir) {
		int leftoverXp = cir.getReturnValueI();

		if (leftoverXp <= 0) {
			return;
		}

		ItemStack bracket = player.getItemBySlot(EquipmentSlot.CHEST);

		if (!BracketLogic.hasChestplate(bracket)) {
			return;
		}

		ItemStack chestplate = BracketLogic.getChestplate(bracket);

		if (!chestplate.isDamaged() || !(BracketLogic.hasMending(bracket) || BracketLogic.hasMending(chestplate))) {
			return;
		}

		int repaired = Math.min(leftoverXp * BracketLogic.MENDING_DURABILITY_PER_XP, chestplate.getDamageValue());
		chestplate.setDamageValue(chestplate.getDamageValue() - repaired);
		BracketLogic.setChestplate(bracket, chestplate);

		int xpUsed = (repaired + BracketLogic.MENDING_DURABILITY_PER_XP - 1) / BracketLogic.MENDING_DURABILITY_PER_XP;
		cir.setReturnValue(Math.max(0, leftoverXp - xpUsed));
	}
}
