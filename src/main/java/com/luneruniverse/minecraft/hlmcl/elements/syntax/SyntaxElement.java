package com.luneruniverse.minecraft.hlmcl.elements.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.elements.valid.ValidElement;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

public abstract class SyntaxElement<V extends ValidElement<S, ?>, S> {
	
	private final ParserRuleContext ctx;
	
	public SyntaxElement(ParserRuleContext ctx) {
		this.ctx = ctx;
	}
	
	public ParserRuleContext getCtx() {
		return ctx;
	}
	
	@Override
	public abstract String toString();
	
	public abstract V validate(ProblemList problems, S state);
	
}
