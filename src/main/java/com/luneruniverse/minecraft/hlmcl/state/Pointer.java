package com.luneruniverse.minecraft.hlmcl.state;

import java.util.function.BiFunction;
import java.util.function.UnaryOperator;

public class Pointer<S extends State<S>> {
	
	private S state;
	
	public Pointer(S state) {
		this.state = state;
	}
	
	public void set(S state) {
		this.state = state;
	}
	
	public S get() {
		return state;
	}
	
	public Pointer<S> copy() {
		return new Pointer<>(state);
	}
	
	public void update(UnaryOperator<S> updater) {
		state = updater.apply(state);
	}
	public <S2> void update(BiFunction<S, UnaryOperator<S2>, S> updater1, UnaryOperator<S2> updater2) {
		state = updater1.apply(state, updater2);
	}
	
	public void merge(Pointer<S> branch, BranchType branchType) {
		state = state.merge(branch.state, branchType);
	}
	
}
