package com.luneruniverse.minecraft.hlmcl.state;

public interface UpdatableState<S extends UpdatableState<S, U>, U extends Update<U>> extends State<S> {
	public S update(U update);
}
