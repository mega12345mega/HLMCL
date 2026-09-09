package com.luneruniverse.minecraft.hlmcl.output;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.Tag;

public class LocalVarOutput {
	
	private final ParserRuleContext declarationCtx;
	private final Type type;
	private Tag<?> knownValue;
	
	public LocalVarOutput(ParserRuleContext declarationCtx, Type type) {
		this.declarationCtx = declarationCtx;
		this.type = type;
	}
	
	public ParserRuleContext getDeclarationCtx() {
		return declarationCtx;
	}
	
	public Type getType() {
		return type;
	}
	
	public void setKnownValue(Tag<?> knownValue) {
		this.knownValue = knownValue;
	}
	public void setValueUnknown() {
		knownValue = null;
	}
	public boolean hasKnownValue() {
		return knownValue != null;
	}
	public Tag<?> getKnownValue() {
		return knownValue;
	}
	
}
