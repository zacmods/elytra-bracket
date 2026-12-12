package com.zacmods.armorbrackets.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import com.zacmods.armorbrackets.BracketLogic;

/**
 * Makes the enchantments on the armor inside a worn bracket count
 * (Protection, Thorns, Respiration, Swift Sneak and so on).
 *
 * <p>A bracket can only carry durability enchantments and curses itself, none of which are
 * handled by these two methods, so swapping in the armor here loses nothing.
 *
 * <p>Optional mixin: if a future Minecraft update renames these methods, the game still starts
 * and only these enchantment effects stop applying.
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
	/** "While worn" enchantment effects. */
	@WrapOperation(
			method = "runIterationOnEquipment",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;")
	)
	private static ItemStack armorbrackets$useFittedArmor(LivingEntity entity, EquipmentSlot slot, Operation<ItemStack> original) {
		ItemStack stack = original.call(entity, slot);
		return BracketLogic.hasArmor(stack) ? BracketLogic.getArmor(stack) : stack;
	}

	/** Enchantment attribute bonuses, such as Fire Protection's shorter burning and Swift Sneak's speed. */
	@ModifyVariable(method = "forEachModifier", at = @At("HEAD"), argsOnly = true)
	private static ItemStack armorbrackets$fittedArmorAttributes(ItemStack stack) {
		return BracketLogic.hasArmor(stack) ? BracketLogic.getArmor(stack) : stack;
	}
}
