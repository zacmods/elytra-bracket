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

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

/**
 * 1-Up Pants: each Totem of Undying stored in the pants saves the wearer from death once,
 * exactly like holding a totem.
 *
 * <p>A stored life is only used after vanilla has tried a Totem of Undying held in either hand, so a
 * real totem in your hand always gets used first. {@code LivingEntityMixin} hooks in right after that
 * check (as a held totem would); {@link LivingDeathEvent} is the fallback if the mixin doesn't apply.
 */
public final class OneUpHandler {
	/** Entity event that plays the totem sound, particles and on-screen animation. */
	private static final byte TOTEM_EVENT = 35;

	private OneUpHandler() {
	}

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(OneUpHandler::onDeath);
	}

	/**
	 * Fallback, in case {@code LivingEntityMixin} did not apply: still saves the wearer, but the
	 * vanilla death sound has already played by the time this event fires.
	 */
	/** @return true to cancel the death */
	private static void onDeath(LivingDeathEvent event) {
		if (useStoredLife(event.getEntity(), event.getSource())) {
			event.setCanceled(true);
		}
	}

	/**
	 * Called right after vanilla looked for a Totem of Undying in the wearer's hands and found
	 * none that works. Uses up one stored life and revives the wearer.
	 *
	 * @return true if the wearer was saved
	 */
	public static boolean useStoredLife(LivingEntity entity, DamageSource source) {
		if (entity.level().isClientSide()) {
			return false;
		}

		// Totems never work against /kill or falling out of the world; neither do the pants.
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		}

		ItemStack pants = entity.getItemBySlot(EquipmentSlot.LEGS);
		int lives = BracketLogic.holdsTotems(pants) ? BracketLogic.getTotems(pants) : 0;

		if (lives <= 0) {
			return false;
		}

		BracketLogic.setTotems(pants, lives - 1);
		revive(entity);
		return true;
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
