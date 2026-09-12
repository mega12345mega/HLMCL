package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public abstract class SyntaxNode<V extends ValidNode> {
	
	private final ParserRuleContext ctx;
	
	public SyntaxNode(ParserRuleContext ctx) {
		this.ctx = ctx;
	}
	
	public ParserRuleContext getCtx() {
		return ctx;
	}
	
	public abstract String getName();
	public abstract Tree<SyntaxNode<?>> toTree();
	
	public abstract V validate(ProblemList problems, Pointer<LocalVarState> state);
	
	@Override
	public String toString() {
		return toTree().map(SyntaxNode::getName).toString();
	}
	
}
