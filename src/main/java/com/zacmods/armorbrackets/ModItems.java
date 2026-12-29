package com.zacmods.armorbrackets;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.zacmods.armorbrackets.item.BeaconHeadItem;
import com.zacmods.armorbrackets.item.BracketItem;

/** The four brackets. NeoForge registers them during loading, so use {@code .get()} to reach the item. */
public final class ModItems {
	private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ArmorBrackets.MOD_ID);

	/** An elytra built as a frame that holds a chestplate. Same stats as a vanilla elytra. */
	public static final DeferredItem<BracketItem> ELYTRA_BRACKET = ITEMS.registerItem("elytra_bracket",
			// The properties are set inside the factory, which NeoForge calls during registration,
			// so this works on every NeoForge from 1.21.4 on (the UnaryOperator overload is 1.21.11+).
			properties -> new BracketItem(properties
					.durability(432)
					.rarity(Rarity.EPIC)
					.component(DataComponents.GLIDER, Unit.INSTANCE)
					.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST)
							.setEquipSound(SoundEvents.ARMOR_EQUIP_ELYTRA)
							.setAsset(EquipmentAssets.ELYTRA)
							.setDamageOnHurt(false)
							.build())
					.repairable(Items.PHANTOM_MEMBRANE),
					EquipmentSlot.CHEST));

	/** Holds leggings and any number of Totems of Undying (up to 64), one life each. */
	public static final DeferredItem<BracketItem> ONE_UP_PANTS = ITEMS.registerItem("one_up_pants",
			// The properties are set inside the factory, which NeoForge calls during registration,
			// so this works on every NeoForge from 1.21.4 on (the UnaryOperator overload is 1.21.11+).
			properties -> new BracketItem(properties
					.stacksTo(1)
					.rarity(Rarity.RARE)
					.component(DataComponents.EQUIPPABLE, frame(EquipmentSlot.LEGS, SoundEvents.ARMOR_EQUIP_GOLD)),
					EquipmentSlot.LEGS));

	/** Holds a helmet and gives one beacon effect while worn. */
	public static final DeferredItem<BeaconHeadItem> BEACON_HEAD = ITEMS.registerItem("beacon_head",
			// The properties are set inside the factory, which NeoForge calls during registration,
			// so this works on every NeoForge from 1.21.4 on (the UnaryOperator overload is 1.21.11+).
			properties -> new BeaconHeadItem(properties
					.stacksTo(1)
					.rarity(Rarity.RARE)
					.component(ModComponents.BEACON_LEVEL.get(), 1)
					.component(DataComponents.EQUIPPABLE, frame(EquipmentSlot.HEAD, SoundEvents.ARMOR_EQUIP_IRON)),
					EquipmentSlot.HEAD));

	/** Holds boots and lets the wearer walk on powder snow without freezing, like leather boots do. */
	public static final DeferredItem<BracketItem> SNOWSHOES = ITEMS.registerItem("snowshoes",
			// The properties are set inside the factory, which NeoForge calls during registration,
			// so this works on every NeoForge from 1.21.4 on (the UnaryOperator overload is 1.21.11+).
			properties -> new BracketItem(properties
					.stacksTo(1)
					.rarity(Rarity.UNCOMMON)
					.component(DataComponents.EQUIPPABLE, frame(EquipmentSlot.FEET, SoundEvents.ARMOR_EQUIP_LEATHER)),
					EquipmentSlot.FEET));

	private ModItems() {
	}

	/**
	 * Equippable settings for the head, leg and feet frames. They borrow the elytra's equipment model,
	 * which has nothing to draw on the head, legs or feet, so the frame itself is invisible on the player
	 * and only the fitted armor shows. (It also stops the game from drawing the item icon on the head.)
	 */
	private static Equippable frame(EquipmentSlot slot, Holder<SoundEvent> equipSound) {
		return Equippable.builder(slot)
				.setEquipSound(equipSound)
				.setAsset(EquipmentAssets.ELYTRA)
				.setDamageOnHurt(false)
				.build();
	}

	public static void register(IEventBus modBus) {
		ITEMS.register(modBus);
	}
}
