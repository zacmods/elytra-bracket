package com.zacmods.elytrabracket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.item.v1.ItemClickBehaviorCallback;
import net.fabricmc.fabric.api.util.EventResult;

public class ElytraBracket implements ModInitializer {
	public static final String MOD_ID = "elytrabracket";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** The chestplate held by a bracket. Missing = the bracket is empty. */
	public static final DataComponentType<StoredChestplate> STORED_CHESTPLATE = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			id("stored_chestplate"),
			DataComponentType.<StoredChestplate>builder()
					.persistent(StoredChestplate.CODEC)
					.networkSynchronized(StoredChestplate.STREAM_CODEC)
					.build()
	);

	public static final ResourceKey<Item> ELYTRA_BRACKET_KEY = ResourceKey.create(Registries.ITEM, id("elytra_bracket"));

	/**
	 * Built exactly like the vanilla elytra: same durability, rarity, repair item, glider component
	 * and elytra wings model on the player. Only the inventory icon is different.
	 */
	public static final Item ELYTRA_BRACKET = Registry.register(
			BuiltInRegistries.ITEM,
			ELYTRA_BRACKET_KEY,
			new BracketItem(new Item.Properties()
					.durability(432)
					.component(DataComponents.RARITY, Rarity.EPIC)
					.component(DataComponents.GLIDER, Unit.INSTANCE)
					.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST)
							.setEquipSound(SoundEvents.ARMOR_EQUIP_ELYTRA)
							.setAsset(EquipmentAssets.ELYTRA)
							.setDamageOnHurt(false)
							.build())
					.repairable(Items.PHANTOM_MEMBRANE)
					.setId(ELYTRA_BRACKET_KEY))
	);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(output -> output.insertAfter(Items.ELYTRA, ELYTRA_BRACKET));

		registerInventoryClicks();
		registerRightClickInHand();
		registerChestplateWear();

		LOGGER.info("Elytra Bracket loaded");
	}

	/**
	 * Inside any inventory screen, bundle-style:
	 * right-click a chestplate onto a bracket to fit it (swapping out any chestplate already there);
	 * right-click a bracket with an empty cursor to take its chestplate out.
	 * Left-click is untouched, so the bracket itself moves like any other item.
	 */
	private static void registerInventoryClicks() {
		ItemClickBehaviorCallback.EVENT.register((hoveredItem, hoveredSlot, carried, carriedAccess, clickAction, player) -> {
			if (clickAction != ClickAction.SECONDARY || !BracketLogic.isBracket(hoveredItem)) {
				return EventResult.PASS;
			}

			// Skip slots the player cannot put things into, such as crafting result slots.
			if (!hoveredSlot.mayPlace(hoveredItem)) {
				return EventResult.PASS;
			}

			ItemStack inside = BracketLogic.getChestplate(hoveredItem);

			if (carried.isEmpty()) {
				if (inside.isEmpty()) {
					return EventResult.PASS;
				}

				BracketLogic.setChestplate(hoveredItem, ItemStack.EMPTY);
				carriedAccess.set(inside);
			} else if (BracketLogic.canHold(carried)) {
				BracketLogic.setChestplate(hoveredItem, carried.copy());
				carriedAccess.set(inside); // the old chestplate, or empty
			} else {
				return EventResult.PASS;
			}

			hoveredSlot.setChanged();
			playFitSound(player);
			return EventResult.DENY;
		});
	}

	/**
	 * While wearing a bracket, right-clicking with a chestplate in hand fits it into the bracket
	 * (any chestplate already inside goes to your hand). Sneak + right-click keeps the vanilla
	 * behaviour of swapping the whole chest slot.
	 */
	private static void registerRightClickInHand() {
		UseItemCallback.EVENT.register((player, level, hand) -> {
			if (player.isSpectator() || player.isShiftKeyDown()) {
				return InteractionResult.PASS;
			}

			ItemStack held = player.getItemInHand(hand);
			ItemStack worn = player.getItemBySlot(EquipmentSlot.CHEST);

			if (!BracketLogic.isBracket(worn) || !BracketLogic.canHold(held)) {
				return InteractionResult.PASS;
			}

			if (!level.isClientSide()) {
				ItemStack inside = BracketLogic.getChestplate(worn);
				BracketLogic.setChestplate(worn, held.copy());
				player.setItemInHand(hand, inside);
				playFitSound(player);
			}

			return InteractionResult.SUCCESS;
		});
	}

	/**
	 * The bracket itself never takes armor damage (like an elytra), so the chestplate inside
	 * is worn down here, the same way vanilla wears down a normal chestplate.
	 */
	private static void registerChestplateWear() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
			if (blocked || damageTaken <= 0.0F || source.typeHolder().is(DamageTypeTags.BYPASSES_ARMOR)) {
				return;
			}

			ItemStack worn = entity.getItemBySlot(EquipmentSlot.CHEST);

			if (!BracketLogic.hasChestplate(worn)) {
				return;
			}

			ItemStack chestplate = BracketLogic.getChestplate(worn);

			if (!chestplate.isDamageableItem() || !chestplate.canBeHurtBy(source)) {
				return;
			}

			int wear = (int) Math.max(1.0F, damageTaken / 4.0F);
			chestplate.hurtAndBreak(wear, entity, EquipmentSlot.CHEST);

			// If it broke, the copy is now empty and the bracket is cleared.
			BracketLogic.setChestplate(worn, chestplate);
		});
	}

	private static void playFitSound(Player player) {
		if (!player.level().isClientSide()) {
			player.level().playSound((Player) null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.PLAYERS, 0.8F, 1.0F);
		}
	}
}
