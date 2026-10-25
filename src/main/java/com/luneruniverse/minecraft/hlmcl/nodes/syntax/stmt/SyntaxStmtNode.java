package com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt.ValidStmtNode;

public abstract class SyntaxStmtNode<V extends ValidStmtNode> extends SyntaxNode<V> {
	
	public SyntaxStmtNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
}
