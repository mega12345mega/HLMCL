package com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidPathElementNode;

public abstract class SyntaxPathElementNode<V extends ValidPathElementNode<?>> extends SyntaxNode<V> {
	
	public SyntaxPathElementNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
}
