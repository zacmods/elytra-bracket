package com.zacmods.elytrabracket;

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
 * The chestplate that sits inside an Elytra Bracket.
 *
 * <p>Stored as an immutable item + component patch (the same shape Fabric's transfer API uses),
 * so it saves to disk, syncs to clients, and compares by value.
 */
public record StoredChestplate(Holder<Item> item, DataComponentPatch components) {
	public static final Codec<StoredChestplate> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("item").forGetter(StoredChestplate::item),
			DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(StoredChestplate::components)
	).apply(instance, StoredChestplate::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, StoredChestplate> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.holderRegistry(Registries.ITEM), StoredChestplate::item,
			DataComponentPatch.STREAM_CODEC, StoredChestplate::components,
			StoredChestplate::new
	);

	public static StoredChestplate of(ItemStack stack) {
		return new StoredChestplate(stack.getItem().builtInRegistryHolder(), stack.getComponentsPatch());
	}

	/** Returns a fresh copy of the stored chestplate. Changing it does not change the bracket. */
	public ItemStack toStack() {
		return new ItemStack(this.item, 1, this.components);
	}
}
