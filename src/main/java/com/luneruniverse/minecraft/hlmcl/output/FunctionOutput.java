package com.luneruniverse.minecraft.hlmcl.output;

import java.util.HashMap;
import java.util.Map;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class FunctionOutput {
	
	private final Map<String, LocalVarOutput> localVars;
	private final StringBuilder builder;
	
	public FunctionOutput() {
		this.localVars = new HashMap<>();
		this.builder = new StringBuilder();
	}
	
	public void addLocalVar(String name, ParserRuleContext declarationCtx, PrimitiveType type) {
		if (localVars.containsKey(name))
			throw new IllegalArgumentException("Variable already exists");
		
		localVars.put(name, new LocalVarOutput(declarationCtx, type));
	}
	
	public boolean hasLocalVar(String name) {
		return localVars.containsKey(name);
	}
	
	public LocalVarOutput getLocalVar(String name) {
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
