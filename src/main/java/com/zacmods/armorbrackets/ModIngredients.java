package com.zacmods.armorbrackets;

import net.minecraftforge.common.crafting.ingredients.IIngredientSerializer;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import com.zacmods.armorbrackets.recipe.LevelOneBeaconHeadIngredient;

/** Recipe ingredient types: {@code armorbrackets:level_one_beacon_head}. */
public final class ModIngredients {
	private static final DeferredRegister<IIngredientSerializer<?>> INGREDIENTS =
			DeferredRegister.create(ForgeRegistries.Keys.INGREDIENT_SERIALIZERS, ArmorBrackets.MOD_ID);

	static {
		INGREDIENTS.register("level_one_beacon_head", () -> LevelOneBeaconHeadIngredient.SERIALIZER);
	}

	private ModIngredients() {
	}

	public static void register(BusGroup modBus) {
		INGREDIENTS.register(modBus);
	}
}
