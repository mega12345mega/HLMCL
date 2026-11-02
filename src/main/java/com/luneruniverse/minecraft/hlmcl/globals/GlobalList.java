package com.luneruniverse.minecraft.hlmcl.globals;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class GlobalList {
	
	private final Map<String, VariableGlobal> variables;
	private final Map<String, FunctionGlobal> functions;
	
	public GlobalList() {
		variables = new HashMap<>();
		functions = new HashMap<>();
	}
	
	public void addVariable(VariableGlobal variable) {
		if (variables.containsKey(variable.getName()))
			throw new IllegalArgumentException("Variable already exists: " + variable.getName());
		
		variables.put(variable.getName(), variable);
	}
	
	public VariableGlobal getVariable(String name) {
		if (!variables.containsKey(name))
			throw new IllegalArgumentException("Variable doesn't exist: " + name);
		
		return variables.get(name);
	}
	
	public boolean hasVariable(String name) {
		return variables.containsKey(name);
	}
	
	public Collection<VariableGlobal> getVariables() {
		return Collections.unmodifiableCollection(variables.values());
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
	
	public Collection<FunctionGlobal> getFunctions() {
		return Collections.unmodifiableCollection(functions.values());
	}
	
}
