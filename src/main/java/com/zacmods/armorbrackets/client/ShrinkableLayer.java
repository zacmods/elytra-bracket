package com.zacmods.armorbrackets.client;

/**
 * Added to item layer render states by {@code LayerRenderStateMixin}. A layer marked here is the
 * armor drawn inside a bracket's icon, and is drawn shrunk into the frame's window.
 */
public interface ShrinkableLayer {
	void armorbrackets$setShrunk(boolean shrunk);
}
