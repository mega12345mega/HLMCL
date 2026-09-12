package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidStmtNode;

public abstract class SyntaxStmtNode<V extends ValidStmtNode> extends SyntaxNode<V> {
	
	public SyntaxStmtNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
}
