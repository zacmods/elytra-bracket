package com.zacmods.elytrabracket;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.Equippable;

/** Small helpers for reading and changing the chestplate inside a bracket. */
public final class BracketLogic {
	private BracketLogic() {
	}

	public static boolean isBracket(ItemStack stack) {
		return !stack.isEmpty() && stack.is(ElytraBracket.ELYTRA_BRACKET);
	}

	/** The chestplate inside the bracket, as a copy, or {@link ItemStack#EMPTY}. */
	public static ItemStack getChestplate(ItemStack bracket) {
		if (!isBracket(bracket)) {
			return ItemStack.EMPTY;
		}

		StoredChestplate stored = bracket.get(ElytraBracket.STORED_CHESTPLATE);
		return stored == null ? ItemStack.EMPTY : stored.toStack();
	}

	/** Vanilla Mending repairs 2 durability per XP point. */
	public static final int MENDING_DURABILITY_PER_XP = 2;

	public static boolean hasMending(ItemStack stack) {
		for (Holder<Enchantment> enchantment : stack.getEnchantments().keySet()) {
			if (enchantment.is(Enchantments.MENDING)) {
				return true;
			}
		}

		return false;
	}

	public static boolean hasChestplate(ItemStack bracket) {
		return isBracket(bracket) && bracket.has(ElytraBracket.STORED_CHESTPLATE);
	}

	/**
	 * Whether this stack may be fitted into a bracket: a single chest-slot armor piece that is not
	 * itself a glider (no elytra inside elytra).
	 */
	public static boolean canHold(ItemStack candidate) {
		if (candidate.isEmpty() || candidate.getCount() != 1 || isBracket(candidate)) {
			return false;
		}

		if (candidate.has(DataComponents.GLIDER)) {
			return false;
		}

		if (candidate.is(ItemTags.CHEST_ARMOR)) {
			return true;
		}

		// Modded chestplates that forgot the chest_armor tag still count if they equip to the chest.
		Equippable equippable = candidate.get(DataComponents.EQUIPPABLE);
		return equippable != null && equippable.slot() == EquipmentSlot.CHEST;
	}

	/**
	 * Puts a chestplate into the bracket (or empties it when {@code chestplate} is empty).
	 *
	 * <p>The bracket also takes on the chestplate's attribute modifiers (armor, toughness,
	 * knockback resistance), so the game counts the armor while the bracket is worn and the
	 * bracket's tooltip shows it.
	 */
	public static void setChestplate(ItemStack bracket, ItemStack chestplate) {
		if (chestplate.isEmpty()) {
			bracket.remove(ElytraBracket.STORED_CHESTPLATE);
			bracket.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder().build());
			return;
		}

		bracket.set(ElytraBracket.STORED_CHESTPLATE, StoredChestplate.of(chestplate));

		ItemAttributeModifiers modifiers = chestplate.get(DataComponents.ATTRIBUTE_MODIFIERS);
		bracket.set(DataComponents.ATTRIBUTE_MODIFIERS, modifiers != null ? modifiers : ItemAttributeModifiers.builder().build());
	}
}
