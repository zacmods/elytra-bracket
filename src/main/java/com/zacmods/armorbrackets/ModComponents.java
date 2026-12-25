package com.zacmods.armorbrackets;

import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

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
 * <p>NeoForge registers these during loading, so use {@code .get()} to reach the component type.
 */
public final class ModComponents {
	private static final DeferredRegister.DataComponents COMPONENTS =
			DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ArmorBrackets.MOD_ID);

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<StoredArmor>> STORED_ARMOR =
			COMPONENTS.registerComponentType("stored_armor", builder -> builder
					.persistent(StoredArmor.CODEC)
					.networkSynchronized(StoredArmor.STREAM_CODEC));

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TOTEMS =
			COMPONENTS.registerComponentType("totems", builder -> builder
					.persistent(ExtraCodecs.NON_NEGATIVE_INT)
					.networkSynchronized(ByteBufCodecs.VAR_INT));

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> BEACON_EFFECT =
			COMPONENTS.registerComponentType("beacon_effect", builder -> builder
					.persistent(ResourceLocation.CODEC)
					.networkSynchronized(ResourceLocation.STREAM_CODEC));

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> BEACON_LEVEL =
			COMPONENTS.registerComponentType("beacon_level", builder -> builder
					.persistent(Codec.intRange(1, 2))
					.networkSynchronized(ByteBufCodecs.VAR_INT));

	private ModComponents() {
	}

	public static void register(IEventBus modBus) {
		COMPONENTS.register(modBus);
	}
}
