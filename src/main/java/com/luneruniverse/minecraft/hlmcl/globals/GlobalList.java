package com.luneruniverse.minecraft.hlmcl.globals;

import java.util.HashMap;
import java.util.Map;

public class GlobalList {
	
	private final Map<String, FunctionGlobal> functions;
	
	public GlobalList() {
		functions = new HashMap<>();
	}
	
	public void addFunction(FunctionGlobal function) {
		if (functions.containsKey(function.getName()))
			throw new IllegalArgumentException("Function already exists: " + function.getName());
		
		functions.put(function.getName(), function);
	}
	
	public FunctionGlobal getFunction(String name) {
		if (!functions.containsKey(name))
			throw new IllegalArgumentException("Function doesn't exist: " + name);
		
		return functions.get(name);
	}
	
	public boolean hasFunction(String name) {
		return functions.containsKey(name);
	}
	
}
