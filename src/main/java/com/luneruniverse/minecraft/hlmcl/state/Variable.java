package com.luneruniverse.minecraft.hlmcl.state;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.types.Type;

public class Variable {
	
	private final ParserRuleContext declarationCtx;
	private final Type type;
	
	public Variable(ParserRuleContext declarationCtx, Type type) {
		this.declarationCtx = declarationCtx;
		this.type = type;
	}
	
	public ParserRuleContext getDeclarationCtx() {
		return declarationCtx;
	}
	
	public Type getType() {
		return type;
	}
	
}
