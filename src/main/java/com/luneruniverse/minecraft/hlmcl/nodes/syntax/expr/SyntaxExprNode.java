package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;

public abstract class SyntaxExprNode<V extends ValidExprNode<?>> extends SyntaxNode<V> {
	
	public SyntaxExprNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
}
