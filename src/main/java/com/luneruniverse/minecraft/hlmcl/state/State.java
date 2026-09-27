package com.luneruniverse.minecraft.hlmcl.state;

public interface State<S extends State<S>> {
	public S getMergeBase(S branch);
	public S merge(S branch, BranchType branchType);
}
