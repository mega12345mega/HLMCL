package com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.macro.SyntaxMacroNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg.ValidSelectorArgNode;

public abstract class SyntaxSelectorArgNode<V extends ValidSelectorArgNode> extends SyntaxMacroNode<V> {
	
	public SyntaxSelectorArgNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
}
