package com.luneruniverse.minecraft.hlmcl.state;

public interface Branch<T extends Branch<T>> extends State<T> {
	public T branch(BranchType type);
}
