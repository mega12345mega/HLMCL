package com.luneruniverse.minecraft.hlmcl;

import java.util.HashMap;
import java.util.Map;

public class FunctionOutput {
	
	private final Map<String, PrimitiveType> localVars;
	private final StringBuilder builder;
	
	public FunctionOutput() {
		this.localVars = new HashMap<>();
		this.builder = new StringBuilder();
	}
	
	public void addLocalVar(String name, PrimitiveType type) {
		localVars.put(name, type);
	}
	
	public boolean hasLocalVar(String name) {
		return localVars.containsKey(name);
	}
	
	public PrimitiveType getLocalVarType(String name) {
		return localVars.get(name);
	}
	
	public String getContents() {
		return builder.toString();
	}
	
	public void println(String line) {
		builder.append(line);
		builder.append('\n');
	}
	
	public void popStack() {
		println("data remove storage hlmcl:data stack[-1]");
	}
	
}
