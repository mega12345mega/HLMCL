package com.luneruniverse.minecraft.hlmcl;

public record Identifier(String namespace, String path) {
	
	public static boolean isCharAllowed(char c) {
		return c >= '0' && c <= '9' || c >= 'a' && c <= 'z' || c == '_' || c == ':' || c == '/' || c == '.' || c == '-';
	}
	
	public static boolean isCharsAllowed(String str) {
		for (char c : str.toCharArray()) {
			if (!isCharAllowed(c))
				return false;
		}
		return true;
	}
	
	public static final Identifier LOAD_FUNCTION_TAG = new Identifier("minecraft", "load");
	
	@Override
	public String toString() {
		return namespace + ":" + path;
	}
	
}
