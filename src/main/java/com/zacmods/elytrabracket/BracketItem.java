package com.zacmods.elytrabracket;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The Elytra Bracket. All of the elytra behaviour (gliding, wings on the player, durability,
 * firework boosting) comes from vanilla data components set in {@link ElytraBracket}.
 */
public class BracketItem extends Item {
	public BracketItem(Item.Properties properties) {
		super(properties);
	}

	/** If a bracket burns or is blown up as a dropped item, the chestplate inside falls out instead of vanishing. */
	@Override
	public void onDestroyed(ItemEntity itemEntity) {
		Level level = itemEntity.level();

		if (level.isClientSide()) {
			return;
		}

		ItemStack chestplate = BracketLogic.getChestplate(itemEntity.getItem());

		if (!chestplate.isEmpty()) {
			BracketLogic.setChestplate(itemEntity.getItem(), ItemStack.EMPTY);
			level.addFreshEntity(new ItemEntity(level, itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), chestplate));
		}
	}
}
