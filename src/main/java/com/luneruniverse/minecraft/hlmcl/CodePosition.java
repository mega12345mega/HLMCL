package com.luneruniverse.minecraft.hlmcl;

/**
 * @param code
 * @param index 0-indexed
 * @param line 1-indexed
 * @param column 0-indexed
 */
public record CodePosition(Code code, int index, int line, int column) {
	
}
