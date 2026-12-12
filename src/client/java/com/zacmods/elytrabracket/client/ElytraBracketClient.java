package com.zacmods.elytrabracket.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;

import com.zacmods.elytrabracket.BracketLogic;

public class ElytraBracketClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			if (!BracketLogic.isBracket(stack)) {
				return;
			}

			List<Component> extra = new ArrayList<>();
			ItemStack chestplate = BracketLogic.getChestplate(stack);

			if (chestplate.isEmpty()) {
				extra.add(Component.translatable("tooltip.elytrabracket.empty").withStyle(ChatFormatting.GRAY));
				extra.add(Component.translatable("tooltip.elytrabracket.how_to_fit").withStyle(ChatFormatting.DARK_GRAY));
			} else {
				extra.add(Component.translatable("tooltip.elytrabracket.holding", chestplate.getHoverName()).withStyle(ChatFormatting.GRAY));

				chestplate.getEnchantments().addToTooltip(context,
						line -> extra.add(Component.literal("  ").append(line)), flag, chestplate.getComponents());

				if (chestplate.isDamageableItem()) {
					int max = chestplate.getMaxDamage();
					extra.add(Component.translatable("tooltip.elytrabracket.chestplate_durability",
							max - chestplate.getDamageValue(), max).withStyle(ChatFormatting.DARK_GRAY));
				}

				extra.add(Component.translatable("tooltip.elytrabracket.how_to_remove").withStyle(ChatFormatting.DARK_GRAY));
			}

			// Right under the item name.
			lines.addAll(Math.min(1, lines.size()), extra);
		});
	}
}
