package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.ProblemList;

public abstract class Node {
	
	private final ParserRuleContext context;
	
	public Node(ParserRuleContext context) {
		this.context = context;
	}
	
	public ParserRuleContext getContext() {
		return context;
	}
	
	public abstract void validate(ProblemList problems);
	
	@Override
	public abstract String toString();
	
}
