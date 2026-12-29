package com.zacmods.armorbrackets;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

import com.zacmods.armorbrackets.client.ArmorBracketsClient;
import com.zacmods.armorbrackets.item.BracketItem;

/**
 * Armor Brackets: wearable frames that hold a normal armor piece and add something of their own.
 * <ul>
 *     <li>Elytra Bracket (chest): an elytra that holds a chestplate.</li>
 *     <li>1-Up Pants (legs): hold leggings and Totems of Undying, one extra life each.</li>
 *     <li>Beacon Head (head): holds a helmet and gives one beacon effect.</li>
 *     <li>Snowshoes (feet): hold boots and walk on powder snow without freezing.</li>
 * </ul>
 */
@Mod(ArmorBrackets.MOD_ID)
public class ArmorBrackets {
	public static final String MOD_ID = "armorbrackets";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	public ArmorBrackets() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		ModComponents.register(modBus);
		ModItems.register(modBus);
		ModIngredients.register(modBus);
		modBus.addListener(ArmorBrackets::addToCreativeMenu);

		OneUpHandler.register();
		BeaconHeadHandler.register();
		MinecraftForge.EVENT_BUS.addListener(ArmorBrackets::onRightClickInHand);
		// Runs after every other listener, and only if nothing cancelled the damage.
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, LivingDamageEvent.class, ArmorBrackets::onDamaged);

		if (FMLEnvironment.dist == Dist.CLIENT) {
			ArmorBracketsClient.init(modBus);
		}

		LOGGER.info("Armor Brackets loaded");
	}

	private static void addToCreativeMenu(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() != CreativeModeTabs.TOOLS_AND_UTILITIES) {
			return;
		}

		List<ItemStack> stacks = new ArrayList<>();
		stacks.add(new ItemStack(ModItems.ELYTRA_BRACKET.get()));

		ItemStack pants = new ItemStack(ModItems.ONE_UP_PANTS.get());
		BracketLogic.setTotems(pants, 1);
		stacks.add(pants);

		for (int level = 1; level <= 2; level++) {
			for (ResourceLocation effect : BeaconHeadHandler.EFFECTS) {
				stacks.add(BeaconHeadHandler.create(effect, level));
			}
		}

		stacks.add(new ItemStack(ModItems.SNOWSHOES.get()));

		// Right after the vanilla Elytra, in this order.
		ItemStack previous = new ItemStack(Items.ELYTRA);

		for (ItemStack stack : stacks) {
			event.getEntries().putAfter(previous, stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
			previous = stack;
		}
	}

	/**
	 * Inside any inventory screen, bundle-style right-clicks on a bracket:
	 * <ul>
	 *     <li>with an armor piece for its slot: fits it (any piece already inside comes back to the cursor)</li>
	 *     <li>with a Totem of Undying, on 1-Up Pants: adds one life</li>
	 *     <li>with an empty cursor: takes the armor out; on empty 1-Up Pants, takes one totem out</li>
	 * </ul>
	 * Left-click is untouched, so the bracket itself moves like any other item, contents and all.
	 *
	 * <p>{@link BracketItem#overrideOtherStackedOnMe} (the vanilla hook bundles use) calls this.
	 *
	 * @return true if the click was handled and vanilla should do nothing more
	 */
	public static boolean handleInventoryClick(ItemStack hoveredItem, Slot hoveredSlot, ItemStack carried,
			SlotAccess carriedAccess, ClickAction clickAction, Player player) {
		if (clickAction != ClickAction.SECONDARY || !BracketLogic.isBracket(hoveredItem)) {
			return false;
		}

		// Skip slots the player cannot put things into, such as crafting result slots.
		if (!hoveredSlot.mayPlace(hoveredItem)) {
			return false;
		}

		if (carried.isEmpty()) {
			ItemStack armor = BracketLogic.getArmor(hoveredItem);

			if (!armor.isEmpty()) {
				BracketLogic.setArmor(hoveredItem, ItemStack.EMPTY);
				carriedAccess.set(armor);
			} else if (BracketLogic.getTotems(hoveredItem) > 0) {
				BracketLogic.setTotems(hoveredItem, BracketLogic.getTotems(hoveredItem) - 1);
				carriedAccess.set(new ItemStack(Items.TOTEM_OF_UNDYING));
			} else {
				return false;
			}
		} else if (BracketLogic.canHold(hoveredItem, carried)) {
			ItemStack old = BracketLogic.getArmor(hoveredItem);
			BracketLogic.setArmor(hoveredItem, carried.copy());
			carriedAccess.set(old);
		} else if (BracketLogic.holdsTotems(hoveredItem) && BracketLogic.isTotem(carried)) {
			int totems = BracketLogic.getTotems(hoveredItem);

			if (totems >= BracketLogic.MAX_TOTEMS) {
				// Full: do nothing rather than swapping the pants onto the cursor.
				return true;
			}

			BracketLogic.setTotems(hoveredItem, totems + 1);
			ItemStack rest = carried.copy();
			rest.shrink(1);
			carriedAccess.set(rest.isEmpty() ? ItemStack.EMPTY : rest);
		} else {
			return false;
		}

		hoveredSlot.setChanged();
		playFitSound(player);
		return true;
	}

	/**
	 * While wearing a bracket, right-clicking with a matching armor piece in hand fits it into the
	 * bracket (any piece already inside goes to your hand), and right-clicking with a Totem of
	 * Undying while wearing 1-Up Pants adds a life. Sneak + right-click keeps the vanilla
	 * behaviour of swapping the whole armor slot.
	 */
	/** Cancels the event when handled, so the held item's own right-click does not run as well. */
	private static void onRightClickInHand(PlayerInteractEvent.RightClickItem event) {
		InteractionResult result = handleRightClickInHand(event.getEntity(), event.getLevel(), event.getHand());

		if (result == InteractionResult.PASS) {
			return;
		}

		event.setCancellationResult(result);
		event.setCanceled(true);
	}

	private static InteractionResult handleRightClickInHand(Player player, Level level, InteractionHand hand) {
		if (player.isSpectator() || player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}

		ItemStack held = player.getItemInHand(hand);

		if (BracketLogic.isTotem(held)) {
			ItemStack pants = player.getItemBySlot(EquipmentSlot.LEGS);

			if (!BracketLogic.holdsTotems(pants) || BracketLogic.getTotems(pants) >= BracketLogic.MAX_TOTEMS) {
				return InteractionResult.PASS;
			}

			if (!level.isClientSide()) {
				BracketLogic.setTotems(pants, BracketLogic.getTotems(pants) + 1);
				held.shrink(1);
				playFitSound(player);
			}

			return InteractionResult.SUCCESS;
		}

		for (EquipmentSlot slot : BracketLogic.BRACKET_SLOTS) {
			ItemStack worn = player.getItemBySlot(slot);

			if (!BracketLogic.canHold(worn, held)) {
				continue;
			}

			if (!level.isClientSide()) {
				ItemStack old = BracketLogic.getArmor(worn);
				BracketLogic.setArmor(worn, held.copy());
				player.setItemInHand(hand, old);
				playFitSound(player);
			}

			return InteractionResult.SUCCESS;
		}

		return InteractionResult.PASS;
	}

	/**
	 * Brackets themselves never take armor damage, so the armor inside is worn down here,
	 * the same way vanilla wears down normal armor.
	 */
	private static void onDamaged(LivingDamageEvent event) {
		LivingEntity entity = event.getEntity();
		DamageSource source = event.getSource();
		// Damage that got through a shield, armor, Protection, Resistance and absorption hearts.
		float damageTaken = event.getAmount();

		if (entity.level().isClientSide() || damageTaken <= 0.0F || source.typeHolder().is(DamageTypeTags.BYPASSES_ARMOR)) {
			return;
		}

		int wear = (int) Math.max(1.0F, damageTaken / 4.0F);

		for (EquipmentSlot slot : BracketLogic.BRACKET_SLOTS) {
			ItemStack worn = entity.getItemBySlot(slot);

			if (!BracketLogic.hasArmor(worn)) {
				continue;
			}

			ItemStack armor = BracketLogic.getArmor(worn);

			if (!armor.isDamageableItem() || !armor.canBeHurtBy(source)) {
				continue;
			}

			armor.hurtAndBreak(wear, entity, slot);

			// If it broke, the copy is now empty and the bracket is cleared.
			BracketLogic.setArmor(worn, armor);
		}
	}

	private static void playFitSound(Player player) {
		if (!player.level().isClientSide()) {
			player.level().playSound((Player) null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.PLAYERS, 0.8F, 1.0F);
		}
	}
}
