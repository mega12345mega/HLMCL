package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.RuleContext;

public abstract class Node {
	
	private final RuleContext context;
	
	public Node(RuleContext context) {
		this.context = context;
	}
	
	public RuleContext getContext() {
		return context;
	}
	
	@Override
	public abstract String toString();
	
}
