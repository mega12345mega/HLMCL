package com.luneruniverse.minecraft.hlmcl;

public record Identifier(String namespace, String path) {
	
	public static final Identifier LOAD_FUNCTION_TAG = new Identifier("minecraft", "load");
	
	@Override
	public String toString() {
		return namespace + ":" + path;
	}
	
}
