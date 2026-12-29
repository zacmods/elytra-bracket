package com.zacmods.armorbrackets;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The armor piece fitted into a bracket (helmet, chestplate, leggings or boots).
 *
 * <p>Stored as an immutable item + component patch, so it saves to disk, syncs to clients,
 * and compares by value.
 */
public record StoredArmor(Holder<Item> item, DataComponentPatch components) {
	public static final Codec<StoredArmor> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("item").forGetter(StoredArmor::item),
			DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(StoredArmor::components)
	).apply(instance, StoredArmor::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, StoredArmor> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.holderRegistry(Registries.ITEM), StoredArmor::item,
			DataComponentPatch.STREAM_CODEC, StoredArmor::components,
			StoredArmor::new
	);

	public static StoredArmor of(ItemStack stack) {
		return new StoredArmor(stack.getItem().builtInRegistryHolder(), stack.getComponentsPatch());
	}

	/** Returns a fresh copy of the stored armor. Changing it does not change the bracket. */
	public ItemStack toStack() {
		return new ItemStack(this.item, 1, this.components);
	}
}
