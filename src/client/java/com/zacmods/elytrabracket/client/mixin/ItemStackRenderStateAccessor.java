package com.zacmods.elytrabracket.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;

@Mixin(ItemStackRenderState.class)
public interface ItemStackRenderStateAccessor {
	@Accessor("layers")
	LayerRenderState[] elytrabracket$getLayers();

	@Accessor("activeLayerCount")
	int elytrabracket$getActiveLayerCount();
}
