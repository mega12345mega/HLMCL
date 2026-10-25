package com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.ValidSelectorNode;

public abstract class SyntaxSelectorNode<V extends ValidSelectorNode> extends SyntaxNode<V> {
	
	public SyntaxSelectorNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
}
