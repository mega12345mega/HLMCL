package com.luneruniverse.minecraft.hlmcl.state;

import com.luneruniverse.minecraft.hlmcl.state.Branch.Branches;

public class BranchPointer<T extends Branch<T>> implements BranchableState<BranchPointer<T>> {
	
	private T state;
	
	public BranchPointer(T state) {
		this.state = state;
	}
	
	public T get() {
		return state;
	}
	
	@Override
	public BranchPointer<T> copy() {
		return new BranchPointer<>(state);
	}
	
	@Override
	public void next() {
		state = state.next();
	}
	
	@Override
	public BranchPointer<T> copyAndBranch(BranchType type) {
		Branches<T> branches = state.branch(type);
		state = branches.merge();
		return new BranchPointer<>(branches.branch());
	}
	
}
