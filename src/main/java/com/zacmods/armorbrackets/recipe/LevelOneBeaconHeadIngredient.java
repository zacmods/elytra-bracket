package com.zacmods.armorbrackets.recipe;

import com.mojang.serialization.MapCodec;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.HolderSet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.common.crafting.ingredients.AbstractIngredient;
import net.minecraftforge.common.crafting.ingredients.IIngredientSerializer;

import com.zacmods.armorbrackets.BeaconHeadHandler;
import com.zacmods.armorbrackets.ModItems;

/**
 * Matches a Beacon Head at level I only, so the Nether Star upgrade can't be spent on a head
 * that is already level II. Used in {@code recipe/beacon_head/upgrade.json} as
 * {@code {"type": "armorbrackets:level_one_beacon_head"}}.
 */
public class LevelOneBeaconHeadIngredient extends AbstractIngredient {
	public static final MapCodec<LevelOneBeaconHeadIngredient> CODEC = MapCodec.unit(LevelOneBeaconHeadIngredient::new);
	/** Nothing to send. Built lazily: this class loads before the Beacon Head item is registered. */
	public static final StreamCodec<RegistryFriendlyByteBuf, LevelOneBeaconHeadIngredient> STREAM_CODEC =
			StreamCodec.of((buffer, ingredient) -> {}, buffer -> new LevelOneBeaconHeadIngredient());
	public static final IIngredientSerializer<LevelOneBeaconHeadIngredient> SERIALIZER =
			IIngredientSerializer.simple(CODEC, STREAM_CODEC);

	@SuppressWarnings("deprecation")
	public LevelOneBeaconHeadIngredient() {
		super(HolderSet.direct(ModItems.BEACON_HEAD.get().builtInRegistryHolder()));
	}

	@Override
	public boolean test(@Nullable ItemStack stack) {
		return stack != null && stack.is(ModItems.BEACON_HEAD.get()) && BeaconHeadHandler.getLevel(stack) == 1;
	}

	@Override
	public boolean isSimple() {
		return false;
	}

	@Override
	public IIngredientSerializer<LevelOneBeaconHeadIngredient> serializer() {
		return SERIALIZER;
	}
}
