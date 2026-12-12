package com.zacmods.elytrabracket.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import com.zacmods.elytrabracket.BracketLogic;

/**
 * Makes the enchantments on the chestplate inside a worn bracket count
 * (Protection, Fire/Blast/Projectile Protection, Thorns, and so on).
 *
 * <p>A bracket can only carry durability enchantments and curses itself, none of which are
 * handled by these two methods, so swapping in the chestplate here loses nothing.
 *
 * <p>This mixin is in an optional config: if a future Minecraft update renames these methods,
 * the game still starts and only these enchantment effects stop applying.
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
	/** Protection, Thorns and other "while worn" enchantment effects. */
	@WrapOperation(
			method = "runIterationOnEquipment",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;")
	)
	private static ItemStack elytrabracket$useFittedChestplate(LivingEntity entity, EquipmentSlot slot, Operation<ItemStack> original) {
		ItemStack stack = original.call(entity, slot);

		if (slot == EquipmentSlot.CHEST && BracketLogic.hasChestplate(stack)) {
			return BracketLogic.getChestplate(stack);
		}

		return stack;
	}

	/** Enchantment attribute bonuses, such as Fire Protection's shorter burning and Blast Protection's knockback resistance. */
	@ModifyVariable(method = "forEachModifier", at = @At("HEAD"), argsOnly = true)
	private static ItemStack elytrabracket$fittedChestplateAttributes(ItemStack stack) {
		return BracketLogic.hasChestplate(stack) ? BracketLogic.getChestplate(stack) : stack;
	}
}
