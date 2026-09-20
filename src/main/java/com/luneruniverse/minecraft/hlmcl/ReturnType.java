package com.luneruniverse.minecraft.hlmcl;

import java.util.EnumSet;

public enum ReturnType {
	NONE,
	EXIT,
	RETURN,
	DONE,
	NEXT,
	REDO;
	
	public static final EnumSet<ReturnType> FOR_LOOPS = EnumSet.of(DONE, NEXT, REDO);
}
