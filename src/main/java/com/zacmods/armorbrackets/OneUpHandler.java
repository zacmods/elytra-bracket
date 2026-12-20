package com.zacmods.armorbrackets;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * 1-Up Pants: each Totem of Undying stored in the pants saves the wearer from death once,
 * exactly like holding a totem.
 *
 * <p>NeoForge fires {@link LivingDeathEvent} only after vanilla has already tried a Totem of Undying
 * held in either hand, so a real totem in your hand always gets used first.
 */
public final class OneUpHandler {
	/** Entity event that plays the totem sound, particles and on-screen animation. */
	private static final byte TOTEM_EVENT = 35;

	private OneUpHandler() {
	}

	public static void register() {
		NeoForge.EVENT_BUS.addListener(OneUpHandler::onDeath);
	}

	private static void onDeath(LivingDeathEvent event) {
		LivingEntity entity = event.getEntity();
		DamageSource source = event.getSource();

		if (entity.level().isClientSide()) {
			return;
		}

		// Totems never work against /kill or falling out of the world; neither do the pants.
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return;
		}

		ItemStack pants = entity.getItemBySlot(EquipmentSlot.LEGS);
		int lives = BracketLogic.holdsTotems(pants) ? BracketLogic.getTotems(pants) : 0;

		if (lives <= 0) {
			return;
		}

		BracketLogic.setTotems(pants, lives - 1);
		revive(entity);
		event.setCanceled(true);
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
