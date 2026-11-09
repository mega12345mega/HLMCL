package com.luneruniverse.minecraft.hlmcl.output;

public enum QuoteType {
	ANY('"'),
	DOUBLE('"'),
	SINGLE('\'');
	
	private final char defaultQuote;
	
	private QuoteType(char defaultQuote) {
		this.defaultQuote = defaultQuote;
	}
	
	public char getDefaultQuote() {
		return defaultQuote;
	}
}
