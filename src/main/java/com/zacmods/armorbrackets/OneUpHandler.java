package com.zacmods.armorbrackets;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;

/**
 * 1-Up Pants: each Totem of Undying stored in the pants saves the wearer from death once,
 * exactly like holding a totem.
 */
public final class OneUpHandler {
	/** Entity event that plays the totem sound, particles and on-screen animation. */
	private static final byte TOTEM_EVENT = 35;

	private OneUpHandler() {
	}

	public static void register() {
		ServerLivingEntityEvents.ALLOW_DEATH.register(OneUpHandler::allowDeath);
	}

	private static boolean allowDeath(LivingEntity entity, DamageSource source, float damage) {
		// Totems never work against /kill or falling out of the world; neither do the pants.
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return true;
		}

		// A real totem in either hand gets used first, so the stored lives are saved for later.
		for (InteractionHand hand : InteractionHand.values()) {
			if (entity.getItemInHand(hand).has(DataComponents.DEATH_PROTECTION)) {
				return true;
			}
		}

		ItemStack pants = entity.getItemBySlot(EquipmentSlot.LEGS);
		int lives = BracketLogic.holdsTotems(pants) ? BracketLogic.getTotems(pants) : 0;

		if (lives <= 0) {
			return true;
		}

		BracketLogic.setTotems(pants, lives - 1);
		revive(entity);
		return false;
	}

	/** Same result as vanilla's Totem of Undying. */
	private static void revive(LivingEntity entity) {
		if (entity instanceof ServerPlayer player) {
			player.awardStat(Stats.ITEM_USED.get(Items.TOTEM_OF_UNDYING));
		}

		entity.setHealth(1.0F);
		entity.removeAllEffects();
		entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
		entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
		entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
		entity.level().broadcastEntityEvent(entity, TOTEM_EVENT);
	}
}
