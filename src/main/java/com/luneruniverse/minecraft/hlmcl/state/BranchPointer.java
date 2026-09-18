package com.luneruniverse.minecraft.hlmcl.state;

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
		state = state.copy();
	}
	
	@Override
	public BranchPointer<T> copyAndBranch(BranchType type) {
		next();
		return new BranchPointer<>(state.branch(type));
	}
	
}
