package com.zacmods.armorbrackets;

import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/**
 * Beacon Head: while worn (and only while worn) gives one beacon effect at level I or II.
 * The effect is picked by the block used to craft it, and can be changed at a Smithing Table.
 */
public final class BeaconHeadHandler {
	/** The six beacon powers, in the order they appear in the creative menu. */
	public static final List<ResourceLocation> EFFECTS = List.of(
			ResourceLocation.withDefaultNamespace("speed"),
			ResourceLocation.withDefaultNamespace("haste"),
			ResourceLocation.withDefaultNamespace("resistance"),
			ResourceLocation.withDefaultNamespace("jump_boost"),
			ResourceLocation.withDefaultNamespace("strength"),
			ResourceLocation.withDefaultNamespace("regeneration"));

	/** How long each refresh of the effect lasts, in ticks (15 seconds). */
	private static final int EFFECT_DURATION = 300;
	/** Refresh once the remaining time drops below this, in ticks (10 seconds). */
	private static final int REFRESH_BELOW = 200;
	/** Beacon-style faint particles. Off to keep the screen clean. */
	private static final boolean SHOW_PARTICLES = false;

	private BeaconHeadHandler() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) {
				return;
			}

			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				applyEffect(player, player.getItemBySlot(EquipmentSlot.HEAD));
			}
		});

		// Taking the Beacon Head off removes its effect right away instead of letting it run out.
		ServerEntityEvents.EQUIPMENT_CHANGE.register((entity, slot, previous, current) -> {
			if (slot != EquipmentSlot.HEAD || !previous.is(ModItems.BEACON_HEAD)) {
				return;
			}

			Holder<MobEffect> oldEffect = getEffect(previous);

			if (oldEffect == null) {
				return;
			}

			// Still wearing a Beacon Head with the same power (for example, a helmet was just fitted): keep it.
			if (current.is(ModItems.BEACON_HEAD) && oldEffect.equals(getEffect(current)) && getLevel(current) == getLevel(previous)) {
				return;
			}

			MobEffectInstance active = entity.getEffect(oldEffect);

			if (active != null
					&& active.isAmbient()
					&& active.getAmplifier() == getLevel(previous) - 1
					&& active.getDuration() <= EFFECT_DURATION) {
				entity.removeEffect(oldEffect);
			}
		});
	}

	private static void applyEffect(LivingEntity entity, ItemStack head) {
		if (!head.is(ModItems.BEACON_HEAD)) {
			return;
		}

		Holder<MobEffect> effect = getEffect(head);

		if (effect == null) {
			return;
		}

		int amplifier = getLevel(head) - 1;
		MobEffectInstance current = entity.getEffect(effect);

		// Leave stronger or longer effects (potions, real beacons) alone; only top ours up.
		boolean needsRefresh = current == null
				|| current.getAmplifier() < amplifier
				|| (current.getAmplifier() == amplifier && current.getDuration() < REFRESH_BELOW);

		if (needsRefresh) {
			entity.addEffect(new MobEffectInstance(effect, EFFECT_DURATION, amplifier, true, SHOW_PARTICLES, true));
		}
	}

	public static ItemStack create(ResourceLocation effect, int level) {
		ItemStack stack = new ItemStack(ModItems.BEACON_HEAD);
		stack.set(ModComponents.BEACON_EFFECT, effect);
		stack.set(ModComponents.BEACON_LEVEL, level);
		return stack;
	}

	public static @Nullable Holder<MobEffect> getEffect(ItemStack stack) {
		ResourceLocation id = stack.get(ModComponents.BEACON_EFFECT);

		if (id == null) {
			return null;
		}

		MobEffect effect = BuiltInRegistries.MOB_EFFECT.getValue(id);

		if (effect == null) {
			return null;
		}

		return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect);
	}

	public static int getLevel(ItemStack stack) {
		Integer level = stack.get(ModComponents.BEACON_LEVEL);

		if (level == null) {
			return 1;
		}

		return Math.max(1, Math.min(2, level));
	}
}
