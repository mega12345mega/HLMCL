package com.luneruniverse.minecraft.hlmcl.globals.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.elements.syntax.SyntaxElement;
import com.luneruniverse.minecraft.hlmcl.globals.valid.ValidGlobal;
import com.luneruniverse.minecraft.hlmcl.state.DatapackState;

public abstract class SyntaxGlobal<V extends ValidGlobal> extends SyntaxElement<V, DatapackState> {
	
	public SyntaxGlobal(ParserRuleContext ctx) {
		super(ctx);
	}
	
}
