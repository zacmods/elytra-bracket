package com.zacmods.armorbrackets.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;

import com.zacmods.armorbrackets.BracketLogic;

/**
 * Mending for the armor inside worn brackets.
 *
 * <p>Vanilla first spends the XP orb on damaged Mending gear as usual (this includes the Elytra
 * Bracket's own durability when it has Mending). Whatever XP is left over then repairs the armor
 * inside a worn bracket, if the bracket <i>or</i> the armor has Mending. So an Elytra Bracket with
 * Mending repairs the elytra and the chestplate as if they were one item.
 *
 * <p>Optional mixin: if a future update renames this method, the game still starts.
 */
@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {
	@Inject(method = "repairPlayerItems", at = @At("RETURN"), cancellable = true)
	private void armorbrackets$mendFittedArmor(ServerPlayer player, int amount, CallbackInfoReturnable<Integer> cir) {
		int leftoverXp = cir.getReturnValueI();

		for (EquipmentSlot slot : BracketLogic.BRACKET_SLOTS) {
			if (leftoverXp <= 0) {
				break;
			}

			ItemStack bracket = player.getItemBySlot(slot);

			if (!BracketLogic.hasArmor(bracket)) {
				continue;
			}

			ItemStack armor = BracketLogic.getArmor(bracket);

			if (!armor.isDamaged() || !(BracketLogic.hasMending(bracket) || BracketLogic.hasMending(armor))) {
				continue;
			}

			int perXp = BracketLogic.MENDING_DURABILITY_PER_XP;
			int repaired = Math.min(leftoverXp * perXp, armor.getDamageValue());
			armor.setDamageValue(armor.getDamageValue() - repaired);
			BracketLogic.setArmor(bracket, armor);
			leftoverXp = Math.max(0, leftoverXp - (repaired + perXp - 1) / perXp);
		}

		cir.setReturnValue(leftoverXp);
	}
}
