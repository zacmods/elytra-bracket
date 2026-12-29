package com.zacmods.armorbrackets;

import java.util.function.Function;
import java.util.function.UnaryOperator;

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

import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import com.zacmods.armorbrackets.item.BeaconHeadItem;
import com.zacmods.armorbrackets.item.BracketItem;

/** The four brackets. Forge registers them during loading, so use {@code .get()} to reach the item. */
public final class ModItems {
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ArmorBrackets.MOD_ID);

	/** An elytra built as a frame that holds a chestplate. Same stats as a vanilla elytra. */
	public static final RegistryObject<BracketItem> ELYTRA_BRACKET = register("elytra_bracket",
			properties -> new BracketItem(properties, EquipmentSlot.CHEST),
			properties -> properties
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
	public static final RegistryObject<BracketItem> ONE_UP_PANTS = register("one_up_pants",
			properties -> new BracketItem(properties, EquipmentSlot.LEGS),
			properties -> properties
					.stacksTo(1)
					.rarity(Rarity.RARE)
					.component(DataComponents.EQUIPPABLE, frame(EquipmentSlot.LEGS, SoundEvents.ARMOR_EQUIP_GOLD)));

	/**
	 * Holds a helmet and gives one beacon effect while worn. A head with no
	 * {@code armorbrackets:beacon_level} counts as level I (Forge registers items before
	 * data components, so the level can't be a default component here).
	 */
	public static final RegistryObject<BeaconHeadItem> BEACON_HEAD = register("beacon_head",
			properties -> new BeaconHeadItem(properties, EquipmentSlot.HEAD),
			properties -> properties
					.stacksTo(1)
					.rarity(Rarity.RARE)
					.component(DataComponents.EQUIPPABLE, frame(EquipmentSlot.HEAD, SoundEvents.ARMOR_EQUIP_IRON)));

	/** Holds boots and lets the wearer walk on powder snow without freezing, like leather boots do. */
	public static final RegistryObject<BracketItem> SNOWSHOES = register("snowshoes",
			properties -> new BracketItem(properties, EquipmentSlot.FEET),
			properties -> properties
					.stacksTo(1)
					.rarity(Rarity.UNCOMMON)
					.component(DataComponents.EQUIPPABLE, frame(EquipmentSlot.FEET, SoundEvents.ARMOR_EQUIP_LEATHER)));

	private ModItems() {
	}

	private static <I extends Item> RegistryObject<I> register(String name, Function<Item.Properties, I> factory,
			UnaryOperator<Item.Properties> settings) {
		return ITEMS.register(name, () -> factory.apply(settings.apply(new Item.Properties().setId(ITEMS.key(name)))));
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

	public static void register(BusGroup modBus) {
		ITEMS.register(modBus);
	}
}
