package com.zacmods.armorbrackets;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.Equippable;
import org.jspecify.annotations.Nullable;

import com.zacmods.armorbrackets.item.BracketItem;

/** Small helpers for reading and changing what a bracket holds. */
public final class BracketLogic {
	/** The four worn slots a bracket can be in. */
	public static final EquipmentSlot[] BRACKET_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	/** Most Totems of Undying a pair of 1-Up Pants can hold. */
	public static final int MAX_TOTEMS = 64;

	/** Vanilla Mending repairs 2 durability per XP point. */
	public static final int MENDING_DURABILITY_PER_XP = 2;

	private BracketLogic() {
	}

	public static boolean isBracket(ItemStack stack) {
		return !stack.isEmpty() && stack.getItem() instanceof BracketItem;
	}

	/** The slot a bracket is worn in, or null if this is not a bracket. */
	public static @Nullable EquipmentSlot bracketSlot(ItemStack stack) {
		return stack.getItem() instanceof BracketItem bracket ? bracket.slot() : null;
	}

	/** The armor inside the bracket, as a copy, or {@link ItemStack#EMPTY}. */
	public static ItemStack getArmor(ItemStack bracket) {
		if (!isBracket(bracket)) {
			return ItemStack.EMPTY;
		}

		StoredArmor stored = bracket.get(ModComponents.STORED_ARMOR.get());
		return stored == null ? ItemStack.EMPTY : stored.toStack();
	}

	public static boolean hasArmor(ItemStack bracket) {
		return isBracket(bracket) && bracket.has(ModComponents.STORED_ARMOR.get());
	}

	/**
	 * Whether {@code candidate} can be fitted into {@code bracket}: a single armor piece for the
	 * bracket's slot that is not itself a bracket or a glider.
	 */
	public static boolean canHold(ItemStack bracket, ItemStack candidate) {
		EquipmentSlot slot = bracketSlot(bracket);

		if (slot == null || candidate.isEmpty() || candidate.getCount() != 1 || isBracket(candidate)
				|| candidate.has(DataComponents.GLIDER)) {
			return false;
		}

		Equippable equippable = candidate.get(DataComponents.EQUIPPABLE);
		return equippable != null && equippable.slot() == slot;
	}

	/**
	 * Puts an armor piece into the bracket (or empties it when {@code armor} is empty).
	 *
	 * <p>The bracket also takes on the armor's attribute modifiers (armor, toughness, knockback
	 * resistance), so the game counts them while the bracket is worn and the tooltip shows them.
	 */
	public static void setArmor(ItemStack bracket, ItemStack armor) {
		if (armor.isEmpty()) {
			bracket.remove(ModComponents.STORED_ARMOR.get());
			bracket.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder().build());
			return;
		}

		bracket.set(ModComponents.STORED_ARMOR.get(), StoredArmor.of(armor));

		ItemAttributeModifiers modifiers = armor.get(DataComponents.ATTRIBUTE_MODIFIERS);
		bracket.set(DataComponents.ATTRIBUTE_MODIFIERS, modifiers != null ? modifiers : ItemAttributeModifiers.builder().build());
	}

	public static boolean holdsTotems(ItemStack stack) {
		return stack.is(ModItems.ONE_UP_PANTS.get());
	}

	public static int getTotems(ItemStack stack) {
		Integer totems = stack.get(ModComponents.TOTEMS.get());
		return totems == null ? 0 : Math.max(0, totems);
	}

	public static void setTotems(ItemStack stack, int totems) {
		if (totems <= 0) {
			stack.remove(ModComponents.TOTEMS.get());
		} else {
			stack.set(ModComponents.TOTEMS.get(), Math.min(totems, MAX_TOTEMS));
		}
	}

	/** Whether this entity is wearing Snowshoes, which let it walk on powder snow. */
	public static boolean wearsSnowshoes(Entity entity) {
		return entity instanceof LivingEntity living && living.getItemBySlot(EquipmentSlot.FEET).is(ModItems.SNOWSHOES.get());
	}

	/** Whether any worn bracket holds armor that keeps Piglins calm (gold, in vanilla). */
	public static boolean hasPiglinSafeArmorInBracket(LivingEntity entity) {
		for (EquipmentSlot slot : BRACKET_SLOTS) {
			ItemStack worn = entity.getItemBySlot(slot);
			StoredArmor stored = isBracket(worn) ? worn.get(ModComponents.STORED_ARMOR.get()) : null;

			if (stored != null && stored.item().is(ItemTags.PIGLIN_SAFE_ARMOR)) {
				return true;
			}
		}

		return false;
	}

	public static boolean isTotem(ItemStack stack) {
		return stack.is(Items.TOTEM_OF_UNDYING);
	}

	public static boolean hasMending(ItemStack stack) {
		for (Holder<Enchantment> enchantment : stack.getEnchantments().keySet()) {
			if (enchantment.is(Enchantments.MENDING)) {
				return true;
			}
		}

		return false;
	}
}
