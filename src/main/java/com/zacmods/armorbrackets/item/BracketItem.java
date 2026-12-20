package com.zacmods.armorbrackets.item;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import com.zacmods.armorbrackets.ArmorBrackets;
import com.zacmods.armorbrackets.BracketLogic;

/**
 * A wearable frame that holds one armor piece for its own slot. What the frame does by itself
 * (gliding, extra lives, a beacon effect) comes from its data components and the handlers.
 */
public class BracketItem extends Item {
	private final EquipmentSlot slot;

	public BracketItem(Item.Properties properties, EquipmentSlot slot) {
		super(properties);
		this.slot = slot;
	}

	/** The armor slot this bracket is worn in, and the kind of armor it accepts. */
	public EquipmentSlot slot() {
		return this.slot;
	}

	/** Right-clicking the bracket in an inventory fits or takes out armor and totems. */
	@Override
	public boolean overrideOtherStackedOnMe(ItemStack self, ItemStack other, Slot slot, ClickAction clickAction,
			Player player, SlotAccess carriedItem) {
		return ArmorBrackets.handleInventoryClick(self, slot, other, carriedItem, clickAction, player);
	}

	/** If a dropped bracket burns or is blown up, whatever it holds falls out instead of vanishing. */
	@Override
	public void onDestroyed(ItemEntity itemEntity) {
		Level level = itemEntity.level();

		if (level.isClientSide()) {
			return;
		}

		ItemStack bracket = itemEntity.getItem();
		ItemStack armor = BracketLogic.getArmor(bracket);

		if (!armor.isEmpty()) {
			BracketLogic.setArmor(bracket, ItemStack.EMPTY);
			drop(itemEntity, armor);
		}

		int totems = BracketLogic.getTotems(bracket);
		BracketLogic.setTotems(bracket, 0);

		for (int i = 0; i < totems; i++) {
			drop(itemEntity, new ItemStack(Items.TOTEM_OF_UNDYING));
		}
	}

	private static void drop(ItemEntity from, ItemStack stack) {
		from.level().addFreshEntity(new ItemEntity(from.level(), from.getX(), from.getY(), from.getZ(), stack));
	}
}
