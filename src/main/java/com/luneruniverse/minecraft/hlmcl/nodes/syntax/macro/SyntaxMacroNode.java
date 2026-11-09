package com.luneruniverse.minecraft.hlmcl.nodes.syntax.macro;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.macro.ValidMacroNode;

public abstract class SyntaxMacroNode<V extends ValidMacroNode> extends SyntaxNode<V> {
	
	public SyntaxMacroNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
}
