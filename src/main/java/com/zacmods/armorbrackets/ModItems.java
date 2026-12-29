package com.zacmods.armorbrackets;

import java.util.function.Function;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import com.zacmods.armorbrackets.item.BeaconHeadItem;
import com.zacmods.armorbrackets.item.BracketItem;

public final class ModItems {
	/** An elytra built as a frame that holds a chestplate. Same stats as a vanilla elytra. */
	public static final Item ELYTRA_BRACKET = register("elytra_bracket",
			properties -> new BracketItem(properties, EquipmentSlot.CHEST),
			new Item.Properties()
					.durability(432)
					.rarity(Rarity.EPIC)
					.component(DataComponents.GLIDER, Unit.INSTANCE)
					.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST)
							.setEquipSound(SoundEvents.ARMOR_EQUIP_ELYTRA)
							.setAsset(EquipmentAssets.ELYTRA)
							.setDamageOnHurt(false)
							.build())
					.repairable(Items.PHANTOM_MEMBRANE));

	/** Holds leggings and any number of Totems of Undying (up to 64), one life each. */
	public static final Item ONE_UP_PANTS = register("one_up_pants",
			properties -> new BracketItem(properties, EquipmentSlot.LEGS),
			new Item.Properties()
					.stacksTo(1)
					.rarity(Rarity.RARE)
					.component(DataComponents.EQUIPPABLE, frame(EquipmentSlot.LEGS, SoundEvents.ARMOR_EQUIP_GOLD)));

	/** Holds a helmet and gives one beacon effect while worn. */
	public static final Item BEACON_HEAD = register("beacon_head",
			properties -> new BeaconHeadItem(properties, EquipmentSlot.HEAD),
			new Item.Properties()
					.stacksTo(1)
					.rarity(Rarity.RARE)
					.component(ModComponents.BEACON_LEVEL, 1)
					.component(DataComponents.EQUIPPABLE, frame(EquipmentSlot.HEAD, SoundEvents.ARMOR_EQUIP_IRON)));

	/** Holds boots and lets the wearer walk on powder snow without freezing, like leather boots do. */
	public static final Item SNOWSHOES = register("snowshoes",
			properties -> new BracketItem(properties, EquipmentSlot.FEET),
			new Item.Properties()
					.stacksTo(1)
					.rarity(Rarity.UNCOMMON)
					.component(DataComponents.EQUIPPABLE, frame(EquipmentSlot.FEET, SoundEvents.ARMOR_EQUIP_LEATHER)));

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

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceLocation id = ArmorBrackets.id(name);
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
		return Registry.register(BuiltInRegistries.ITEM, id, factory.apply(properties.setId(key)));
	}

	/** Forces class loading so the items are registered. */
	public static void init() {
	}
}
