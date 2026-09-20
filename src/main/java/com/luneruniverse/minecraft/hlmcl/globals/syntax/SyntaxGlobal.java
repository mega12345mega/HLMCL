package com.luneruniverse.minecraft.hlmcl.globals.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.elements.syntax.SyntaxElement;
import com.luneruniverse.minecraft.hlmcl.globals.Global;
import com.luneruniverse.minecraft.hlmcl.globals.GlobalList;
import com.luneruniverse.minecraft.hlmcl.globals.valid.ValidGlobal;

public abstract class SyntaxGlobal<V extends ValidGlobal<G>, G extends Global> extends SyntaxElement<V, GlobalList> {
	
	private final G global;
	
	public SyntaxGlobal(ParserRuleContext ctx, G global) {
		super(ctx);
		this.global = global;
	}
	
	public G getGlobal() {
		return global;
	}
	
}
