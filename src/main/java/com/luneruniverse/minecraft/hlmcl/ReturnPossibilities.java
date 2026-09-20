package com.luneruniverse.minecraft.hlmcl;

import java.util.EnumSet;
import java.util.Optional;

public class ReturnPossibilities {
	
	public static final ReturnPossibilities NONE = ofPossible();
	
	public static ReturnPossibilities ofGuaranteed(ReturnType type) {
		return new ReturnPossibilities(type, EnumSet.of(type));
	}
	
	public static ReturnPossibilities ofPossible(EnumSet<ReturnType> possible) {
		return new ReturnPossibilities(null, possible);
	}
	public static ReturnPossibilities ofPossible(ReturnType... possible) {
		return ofPossible(Util.enumSetOf(ReturnType.class, possible));
	}
	
	private final ReturnType guaranteed;
	private final EnumSet<ReturnType> possible;
	
	private ReturnPossibilities(ReturnType guaranteed, EnumSet<ReturnType> possible) {
		if (guaranteed == ReturnType.NONE || possible.contains(ReturnType.NONE))
			throw new IllegalArgumentException("NONE is not a valid return possibility");
		
		this.guaranteed = guaranteed;
		this.possible = possible;
	}
	
	public boolean isGuaranteed() {
		return guaranteed != null;
	}
	
	public ReturnType getGuaranteed() {
		if (guaranteed == null)
			throw new IllegalStateException("Return type isn't guaranteed");
		
		return guaranteed;
	}
	
	public EnumSet<ReturnType> getPossible() {
		return possible;
	}
	
	public ReturnPossibilities onlyPossible() {
		if (guaranteed == null)
			return this;
		return ofPossible(possible);
	}
	
	public ReturnPossibilities followedBy(ReturnPossibilities other) {
		if (guaranteed != null)
			return this;
		if (possible.isEmpty())
			return other;
		
		EnumSet<ReturnType> possible = this.possible.clone();
		possible.addAll(other.possible);
		return ofPossible(possible);
	}
	
	public ReturnPossibilities forContainingIf(Optional<Boolean> conditionValue) {
		if (conditionValue.isEmpty())
			return onlyPossible();
		if (conditionValue.get())
			return this;
		return NONE;
	}
	
	public ReturnPossibilities forContainingLoop(Optional<Boolean> conditionValue) {
		if (conditionValue.isEmpty()) {
			EnumSet<ReturnType> possible = this.possible.clone();
			possible.removeAll(ReturnType.FOR_LOOPS);
			return ofPossible(possible);
		}
		if (conditionValue.get()) {
			if (guaranteed != null) {
				if (ReturnType.FOR_LOOPS.contains(guaranteed))
					return NONE;
				return this;
			}
			EnumSet<ReturnType> possible = this.possible.clone();
			possible.removeAll(ReturnType.FOR_LOOPS);
			return ofPossible(possible);
		}
		return NONE;
	}
	
}
