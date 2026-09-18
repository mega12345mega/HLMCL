package com.luneruniverse.minecraft.hlmcl.state;

public interface BranchableState<T extends BranchableState<T>> extends State<T> {
	public void next();
	public T copyAndBranch(BranchType type);
}
