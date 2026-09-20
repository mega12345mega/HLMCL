package com.luneruniverse.minecraft.hlmcl.output;

public interface CallableOutput {
	public String getIdentifier();
	
	public default String getCallString() {
		return "function " + getIdentifier();
	}
}
