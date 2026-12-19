package com.luneruniverse.minecraft.hlmcl.nodes;

import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public enum CommandOutput {
	RESULT(PrimitiveType.INT),
	SUCCESS(PrimitiveType.BOOL);
	
	private final PrimitiveType type;
	
	private CommandOutput(PrimitiveType type) {
		this.type = type;
	}
	
	public PrimitiveType getType() {
		return type;
	}
}
