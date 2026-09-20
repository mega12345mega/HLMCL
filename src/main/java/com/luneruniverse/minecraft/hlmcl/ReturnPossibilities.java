package com.luneruniverse.minecraft.hlmcl;

import java.util.EnumSet;
import java.util.Optional;

public class ReturnPossibilities {
	
	public static final ReturnPossibilities NONE = ofPossible();
	
	public static ReturnPossibilities ofGuaranteed(EnumSet<ReturnType> guaranteed) {
		return new ReturnPossibilities(guaranteed, guaranteed);
	}
	public static ReturnPossibilities ofGuaranteed(ReturnType... guaranteed) {
		return ofGuaranteed(Util.enumSetOf(ReturnType.class, guaranteed));
	}
	
	public static ReturnPossibilities ofPossible(EnumSet<ReturnType> possible) {
		return new ReturnPossibilities(null, possible);
	}
	public static ReturnPossibilities ofPossible(ReturnType... possible) {
		return ofPossible(Util.enumSetOf(ReturnType.class, possible));
	}
	
	private final EnumSet<ReturnType> guaranteed;
	private final EnumSet<ReturnType> possible;
	
	private ReturnPossibilities(EnumSet<ReturnType> guaranteed, EnumSet<ReturnType> possible) {
		if (guaranteed != null && guaranteed.contains(ReturnType.NONE) || possible.contains(ReturnType.NONE))
			throw new IllegalArgumentException("NONE is not a valid return possibility");
		if (guaranteed != null && guaranteed.isEmpty())
			throw new IllegalArgumentException("guaranteed cannot be empty");
		
		this.guaranteed = guaranteed;
		this.possible = possible;
	}
	
	public boolean isGuaranteed() {
		return guaranteed != null;
	}
	
	public EnumSet<ReturnType> getGuaranteed() {
		if (guaranteed == null)
			throw new IllegalStateException("Return type isn't guaranteed");
		
		return guaranteed;
	}
	
	public boolean isGuaranteedOneOf(EnumSet<ReturnType> types) {
		return guaranteed != null && types.containsAll(guaranteed);
	}
	public boolean isGuaranteedOneOf(ReturnType... types) {
		return isGuaranteedOneOf(Util.enumSetOf(ReturnType.class, types));
	}
	
	public EnumSet<ReturnType> getPossible() {
		return possible;
	}
	
	public ReturnPossibilities onlyPossible() {
		if (guaranteed == null)
			return this;
		return ofPossible(possible);
	}
	
	public ReturnPossibilities or(ReturnPossibilities other) {
		if (guaranteed != null && other.guaranteed != null)
			return ofGuaranteed(Util.union(guaranteed, other.guaranteed));
		return ofPossible(Util.union(possible, other.possible));
	}
	
	public ReturnPossibilities followedBy(ReturnPossibilities other) {
		if (guaranteed != null)
			return this;
		if (other.guaranteed != null)
			return ofGuaranteed(Util.union(possible, other.guaranteed));
		return ofPossible(Util.union(possible, other.possible));
	}
	
	public ReturnPossibilities onlyIf(Optional<Boolean> conditionValue) {
		if (conditionValue.isEmpty())
			return onlyPossible();
		if (conditionValue.get())
			return this;
		return NONE;
	}
	
	public ReturnPossibilities onlyWhile(Optional<Boolean> conditionValue) {
		if (conditionValue.isEmpty())
			return ofPossible(Util.subtract(possible, ReturnType.FOR_LOOPS));
		if (conditionValue.get()) {
			if (guaranteed != null) {
				for (ReturnType forLoopType : ReturnType.FOR_LOOPS) {
					if (guaranteed.contains(forLoopType))
						return ofPossible(Util.subtract(possible, ReturnType.FOR_LOOPS));
				}
				return this;
			}
			return ofPossible(Util.subtract(possible, ReturnType.FOR_LOOPS));
		}
		return NONE;
	}
	
}
