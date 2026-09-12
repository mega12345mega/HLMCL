package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprNode;

public abstract class SyntaxExprNode<V extends ValidExprNode<?>> extends SyntaxNode<V> {
	
	public SyntaxExprNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
}
