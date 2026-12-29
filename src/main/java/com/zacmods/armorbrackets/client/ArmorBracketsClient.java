package com.zacmods.armorbrackets.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.zacmods.armorbrackets.ArmorBrackets;
import com.zacmods.armorbrackets.BeaconHeadHandler;
import com.zacmods.armorbrackets.BracketLogic;
import com.zacmods.armorbrackets.ModItems;

/**
 * Client side: tooltips, and the life counter beside the hearts while wearing 1-Up Pants.
 * {@link ArmorBrackets} only calls {@link #init()} on the client.
 */
public final class ArmorBracketsClient {
	private static final ResourceLocation LIFE_ICON = ArmorBrackets.id("hud/life_counter");
	/** Same size as a heart. */
	private static final int ICON_SIZE = 9;
	/** Hearts start 91 px left of the screen's centre; the icon sits one heart-width plus a gap before them. */
	private static final int HEARTS_LEFT_OFFSET = 91;
	/** The first row of hearts sits 39 px above the bottom of the screen. */
	private static final int HEARTS_BOTTOM_OFFSET = 39;
	private static final int GAP = 2;

	private ArmorBracketsClient() {
	}

	public static void init(BusGroup modBus) {
		AddGuiOverlayLayersEvent.getBus(modBus).addListener(ArmorBracketsClient::addHudLayers);
		ItemTooltipEvent.BUS.addListener(ArmorBracketsClient::onTooltip);
	}

	/**
	 * Drawn right after the hotbar group (hotbar, hearts, food, XP). Forge skips that whole part of
	 * the HUD while it is hidden (F1), so this layer is hidden with it.
	 */
	private static void addHudLayers(AddGuiOverlayLayersEvent event) {
		event.getLayeredDraw().addAbove(ForgeLayeredDraw.PRE_SLEEP_STACK, ArmorBrackets.id("life_counter"),
				ForgeLayeredDraw.HOTBAR_AND_DECOS, ArmorBracketsClient::renderLifeCounter);
	}

	/**
	 * The tooltip context comes from vanilla rather than the event: Forge 62 and 63 (Minecraft 26.1
	 * and 26.1.1) have no {@code ItemTooltipEvent#getContext}.
	 */
	private static void onTooltip(ItemTooltipEvent event) {
		Item.TooltipContext context = Item.TooltipContext.of(Minecraft.getInstance().level);
		addTooltip(event.getItemStack(), context, event.getFlags(), event.getToolTip());
	}

	/** A small totem and "x3" just left of the hearts, one per stored life. */
	private static void renderLifeCounter(GuiGraphics graphics, DeltaTracker deltaTracker) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;

		// Only where hearts are shown (not Creative or Spectator).
		if (player == null || minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer()) {
			return;
		}

		ItemStack pants = player.getItemBySlot(EquipmentSlot.LEGS);
		int lives = BracketLogic.holdsTotems(pants) ? BracketLogic.getTotems(pants) : 0;

		if (lives <= 0) {
			return;
		}

		int iconX = graphics.guiWidth() / 2 - HEARTS_LEFT_OFFSET - ICON_SIZE - GAP;
		int y = graphics.guiHeight() - HEARTS_BOTTOM_OFFSET;
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, LIFE_ICON, iconX, y, ICON_SIZE, ICON_SIZE);

		Font font = minecraft.font;
		String count = "x" + lives;
		graphics.drawString(font, count, iconX - 1 - font.width(count), y + 1, 0xFFFFE680, true);
	}

	private static void addTooltip(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context,
			net.minecraft.world.item.TooltipFlag flag, List<Component> lines) {
		if (!BracketLogic.isBracket(stack)) {
			return;
		}

		List<Component> extra = new ArrayList<>();

		if (stack.is(ModItems.BEACON_HEAD.get())) {
			Holder<MobEffect> effect = BeaconHeadHandler.getEffect(stack);

			if (effect == null) {
				extra.add(Component.translatable("tooltip.armorbrackets.beacon_head.unattuned").withStyle(ChatFormatting.GRAY));
			} else {
				MutableComponent name = Component.translatable(effect.value().getDescriptionId());
				int level = BeaconHeadHandler.getLevel(stack);

				if (level > 1) {
					name = Component.translatable("potion.withAmplifier", name,
							Component.translatable("potion.potency." + (level - 1)));
				}

				extra.add(name.withStyle(ChatFormatting.BLUE));
			}
		}

		if (stack.is(ModItems.SNOWSHOES.get())) {
			extra.add(Component.translatable("tooltip.armorbrackets.snowshoes.power").withStyle(ChatFormatting.BLUE));
		}

		if (BracketLogic.holdsTotems(stack)) {
			extra.add(Component.translatable("tooltip.armorbrackets.lives", BracketLogic.getTotems(stack))
					.withStyle(ChatFormatting.GOLD));
		}

		ItemStack armor = BracketLogic.getArmor(stack);
		String kind = kindKey(stack);

		if (armor.isEmpty()) {
			extra.add(Component.translatable("tooltip.armorbrackets.empty." + kind).withStyle(ChatFormatting.GRAY));
		} else {
			extra.add(Component.translatable("tooltip.armorbrackets.holding", armor.getHoverName()).withStyle(ChatFormatting.GRAY));
			armor.getEnchantments().addToTooltip(context,
					line -> extra.add(Component.literal("  ").append(line)), flag, armor.getComponents());

			if (armor.isDamageableItem()) {
				int max = armor.getMaxDamage();
				extra.add(Component.translatable("tooltip.armorbrackets.armor_durability",
						max - armor.getDamageValue(), max).withStyle(ChatFormatting.DARK_GRAY));
			}
		}

		// How-to lines
		extra.add(Component.translatable("tooltip.armorbrackets.how_to_fit." + kind).withStyle(ChatFormatting.DARK_GRAY));

		if (BracketLogic.holdsTotems(stack)) {
			extra.add(Component.translatable("tooltip.armorbrackets.how_to_add_totem").withStyle(ChatFormatting.DARK_GRAY));
		}

		if (!armor.isEmpty()) {
			extra.add(Component.translatable("tooltip.armorbrackets.how_to_remove").withStyle(ChatFormatting.DARK_GRAY));
		} else if (BracketLogic.getTotems(stack) > 0) {
			extra.add(Component.translatable("tooltip.armorbrackets.how_to_remove_totem").withStyle(ChatFormatting.DARK_GRAY));
		}

		if (stack.is(ModItems.BEACON_HEAD.get()) && BeaconHeadHandler.getLevel(stack) < 2) {
			extra.add(Component.translatable("tooltip.armorbrackets.beacon_head.upgrade").withStyle(ChatFormatting.DARK_GRAY));
		}

		// Right under the item name.
		lines.addAll(Math.min(1, lines.size()), extra);
	}

	private static String kindKey(ItemStack bracket) {
		EquipmentSlot slot = BracketLogic.bracketSlot(bracket);

		if (slot == EquipmentSlot.HEAD) {
			return "helmet";
		}

		if (slot == EquipmentSlot.LEGS) {
			return "leggings";
		}

		if (slot == EquipmentSlot.FEET) {
			return "boots";
		}

		return "chestplate";
	}
}
