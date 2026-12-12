package com.zacmods.armorbrackets.item;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import com.zacmods.armorbrackets.BeaconHeadHandler;

public class BeaconHeadItem extends BracketItem {
	public BeaconHeadItem(Properties properties, EquipmentSlot slot) {
		super(properties, slot);
	}

	/** Level II Beacon Heads shimmer like enchanted gear. */
	@Override
	public boolean isFoil(ItemStack stack) {
		return BeaconHeadHandler.getLevel(stack) >= 2 || super.isFoil(stack);
	}
}
