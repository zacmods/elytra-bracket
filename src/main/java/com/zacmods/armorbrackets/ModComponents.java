package com.zacmods.armorbrackets;

import com.mojang.serialization.Codec;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;

/**
 * Item data used by the brackets.
 * <ul>
 *     <li>{@code armorbrackets:stored_armor} - the armor piece fitted into any bracket</li>
 *     <li>{@code armorbrackets:totems} - lives stored in a pair of 1-Up Pants</li>
 *     <li>{@code armorbrackets:beacon_effect} - effect id given by a Beacon Head, e.g. {@code minecraft:speed}</li>
 *     <li>{@code armorbrackets:beacon_level} - 1 or 2</li>
 * </ul>
 * The last three are plain values so recipes (data packs) can set them directly.
 */
public final class ModComponents {
	public static final DataComponentType<StoredArmor> STORED_ARMOR = register("stored_armor",
			DataComponentType.<StoredArmor>builder()
					.persistent(StoredArmor.CODEC)
					.networkSynchronized(StoredArmor.STREAM_CODEC)
					.build());

	public static final DataComponentType<Integer> TOTEMS = register("totems",
			DataComponentType.<Integer>builder()
					.persistent(ExtraCodecs.NON_NEGATIVE_INT)
					.networkSynchronized(ByteBufCodecs.VAR_INT)
					.build());

	public static final DataComponentType<ResourceLocation> BEACON_EFFECT = register("beacon_effect",
			DataComponentType.<ResourceLocation>builder()
					.persistent(ResourceLocation.CODEC)
					.networkSynchronized(ResourceLocation.STREAM_CODEC)
					.build());

	public static final DataComponentType<Integer> BEACON_LEVEL = register("beacon_level",
			DataComponentType.<Integer>builder()
					.persistent(Codec.intRange(1, 2))
					.networkSynchronized(ByteBufCodecs.VAR_INT)
					.build());

	private ModComponents() {
	}

	private static <T> DataComponentType<T> register(String name, DataComponentType<T> type) {
		return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, ArmorBrackets.id(name), type);
	}

	/** Forces class loading so the components are registered. */
	public static void init() {
	}
}
