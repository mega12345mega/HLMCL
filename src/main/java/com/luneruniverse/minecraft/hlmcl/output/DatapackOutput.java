package com.luneruniverse.minecraft.hlmcl.output;

import java.util.HashMap;
import java.util.Map;

public class DatapackOutput {
	
	private final Map<String, FunctionOutput> functions;
	
	public DatapackOutput() {
		functions = new HashMap<>();
	}
	
	public FunctionOutput getFunction(String name) {
		return functions.computeIfAbsent(name, key -> new FunctionOutput());
	}
	
}
