package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

public abstract class Node {
	
	private final ParserRuleContext context;
	
	public Node(ParserRuleContext context) {
		this.context = context;
	}
	
	public ParserRuleContext getContext() {
		return context;
	}
	
	@Override
	public abstract String toString();
	
}
