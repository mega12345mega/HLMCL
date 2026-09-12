package com.luneruniverse.minecraft.hlmcl.state;

import java.util.function.Function;

public class Pointer<T> {
	
	private final Function<Integer, T> state;
	private int stateId;
	
	private Pointer(Function<Integer, T> state, int stateId) {
		this.state = state;
		this.stateId = stateId;
	}
	public Pointer(Function<Integer, T> state) {
		this(state, 0);
	}
	
	public T get() {
		return state.apply(stateId);
	}
	
	public void reset() {
		stateId = 0;
	}
	
	public void next() {
		stateId++;
	}
	
	public Pointer<T> branch() {
		return new Pointer<>(state, stateId);
	}
	
}
