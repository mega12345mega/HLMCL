package com.luneruniverse.minecraft.hlmcl.state;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.globals.VariablePersistence;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class Variable {
	
	public static Variable ofGlobal(ParserRuleContext declarationCtx, VariablePersistence persistence, Type type, String name) {
		return new Variable(declarationCtx, persistence, type, name);
	}
	public static Variable ofLocal(ParserRuleContext declarationCtx, Type type, String name) {
		return new Variable(declarationCtx, null, type, name);
	}
	
	private final ParserRuleContext declarationCtx;
	private final VariablePersistence globalPersistence;
	private final Type type;
	private final String name;
	
	private Variable(ParserRuleContext declarationCtx, VariablePersistence globalPersistence, Type type, String name) {
		this.declarationCtx = declarationCtx;
		this.globalPersistence = globalPersistence;
		this.type = type;
		this.name = name;
	}
	
	public ParserRuleContext getDeclarationCtx() {
		return declarationCtx;
	}
	
	public boolean isGlobal() {
		return globalPersistence != null;
	}
	
	public VariablePersistence getGlobalPersistence() {
		if (globalPersistence == null)
			throw new IllegalStateException("Not a global variable");
		
		return globalPersistence;
	}
	
	public Type getType() {
		return type;
	}
	
	public String getName() {
		return name;
	}
	
	public String getPath() {
		if (isGlobal())
			return "globals." + getGlobalPersistence() + "." + name;
		return "localvars." + name;
	}
	
}
