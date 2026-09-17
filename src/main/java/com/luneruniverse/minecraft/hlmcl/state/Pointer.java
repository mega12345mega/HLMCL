package com.luneruniverse.minecraft.hlmcl.state;

public class Pointer<T extends State<T>> {
	
	private T state;
	
	public Pointer(T state) {
		this.state = state;
	}
	
	public T get() {
		return state;
	}
	
	public void next() {
		state = state.copy();
	}
	
	public Pointer<T> copy() {
		return new Pointer<>(state);
	}
	
	public Pointer<T> copyAndBranch(BranchType type) {
		next();
		return new Pointer<>(state.branch(type));
	}
	
}
