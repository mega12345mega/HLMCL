package com.luneruniverse.minecraft.hlmcl.state;

public interface State<T extends State<T>> {
	public T copy();
	public T branch(BranchType type);
}
