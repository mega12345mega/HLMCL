package com.luneruniverse.minecraft.hlmcl.globals;

public enum VariablePersistence {
	IMMORTAL,
	PROGRAM,
	RUNTIME;
	
	@Override
	public String toString() {
		return name().toLowerCase();
	}
}
