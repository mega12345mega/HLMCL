package com.luneruniverse.minecraft.hlmcl.output;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

import net.querz.nbt.tag.Tag;

public class LocalVarOutput {
	
	private final ParserRuleContext declarationCtx;
	private final PrimitiveType type;
	private Tag<?> knownValue;
	
	public LocalVarOutput(ParserRuleContext declarationCtx, PrimitiveType type) {
		this.declarationCtx = declarationCtx;
		this.type = type;
	}
	
	public ParserRuleContext getDeclarationCtx() {
		return declarationCtx;
	}
	
	public PrimitiveType getType() {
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
