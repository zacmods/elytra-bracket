package com.zacmods.armorbrackets;

import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;

import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Item data used by the brackets.
 * <ul>
 *     <li>{@code armorbrackets:stored_armor} - the armor piece fitted into any bracket</li>
 *     <li>{@code armorbrackets:totems} - lives stored in a pair of 1-Up Pants</li>
 *     <li>{@code armorbrackets:beacon_effect} - effect id given by a Beacon Head, e.g. {@code minecraft:speed}</li>
 *     <li>{@code armorbrackets:beacon_level} - 1 or 2</li>
 * </ul>
 * The last three are plain values so recipes (data packs) can set them directly.
 *
 * <p>Forge registers these during loading, so use {@code .get()} to reach the component type.
 */
public final class ModComponents {
	private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
			DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, ArmorBrackets.MOD_ID);

	public static final RegistryObject<DataComponentType<StoredArmor>> STORED_ARMOR =
			COMPONENTS.register("stored_armor", () -> DataComponentType.<StoredArmor>builder()
					.persistent(StoredArmor.CODEC)
					.networkSynchronized(StoredArmor.STREAM_CODEC).build());

	public static final RegistryObject<DataComponentType<Integer>> TOTEMS =
			COMPONENTS.register("totems", () -> DataComponentType.<Integer>builder()
					.persistent(ExtraCodecs.NON_NEGATIVE_INT)
					.networkSynchronized(ByteBufCodecs.VAR_INT).build());

	public static final RegistryObject<DataComponentType<ResourceLocation>> BEACON_EFFECT =
			COMPONENTS.register("beacon_effect", () -> DataComponentType.<ResourceLocation>builder()
					.persistent(ResourceLocation.CODEC)
					.networkSynchronized(ResourceLocation.STREAM_CODEC).build());

	public static final RegistryObject<DataComponentType<Integer>> BEACON_LEVEL =
			COMPONENTS.register("beacon_level", () -> DataComponentType.<Integer>builder()
					.persistent(Codec.intRange(1, 2))
					.networkSynchronized(ByteBufCodecs.VAR_INT).build());

	private ModComponents() {
	}

	public static void register(BusGroup modBus) {
		COMPONENTS.register(modBus);
	}
}
