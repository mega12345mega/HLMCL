package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.elements.syntax.SyntaxElement;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public abstract class SyntaxNode<V extends ValidNode> extends SyntaxElement<V, Pointer<FunctionState>> {
	
	public SyntaxNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
	@Override
	public String toString() {
		return toTree().map(SyntaxNode::getName).toString();
	}
	public abstract String getName();
	public abstract Tree<SyntaxNode<?>> toTree();
	
}
