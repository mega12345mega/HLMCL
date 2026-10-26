package com.luneruniverse.minecraft.hlmcl.nbt;

public enum SNBTForm {
	/**
	 * Includes quotes around all string values (not all keys)
	 */
	NORMAL,
	/**
	 * Only includes quotes around strings when required
	 */
	MINIMIZED,
	/**
	 * {@link #NORMAL}, with spaces added after colons and commas
	 */
	TEXT;
	
	public String getSpace() {
		return this == TEXT ? " " : "";
	}
}
