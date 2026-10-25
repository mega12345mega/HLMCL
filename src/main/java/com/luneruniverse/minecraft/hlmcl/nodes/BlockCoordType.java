package com.luneruniverse.minecraft.hlmcl.nodes;

public enum BlockCoordType {
	ABSOLUTE(""),
	RELATIVE_WORLD("~"),
	RELATIVE_LOCAL("^");
	
	private final String character;
	
	private BlockCoordType(String character) {
		this.character = character;
	}
	
	public String getCharacter() {
		return character;
	}
}
