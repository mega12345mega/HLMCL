package com.luneruniverse.minecraft.hlmcl;

public class MCFFile {
	
	private final StringBuilder builder;
	
	public MCFFile() {
		builder = new StringBuilder();
	}
	
	public void println(String line) {
		builder.append(line);
		builder.append('\n');
	}
	
	public String getContents() {
		return builder.toString();
	}
	
}
