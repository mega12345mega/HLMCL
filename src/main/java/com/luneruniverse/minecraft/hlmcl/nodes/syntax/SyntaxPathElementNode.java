package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidPathElementNode;

public abstract class SyntaxPathElementNode<V extends ValidPathElementNode<?>> extends SyntaxNode<V> {
	
	public SyntaxPathElementNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
}
