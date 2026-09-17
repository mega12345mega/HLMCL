package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public abstract class ValidNode {
	
	private final SyntaxNode<?> syntax;
	private final Pointer<FunctionState> state;
	
	public ValidNode(SyntaxNode<?> syntax, Pointer<FunctionState> state) {
		this.syntax = syntax;
		this.state = state.copy();
	}
	
	public SyntaxNode<?> getSyntax() {
		return syntax;
	}
	
	public Pointer<FunctionState> getState() {
		return state;
	}
	
	public abstract String getName();
	public abstract Tree<ValidNode> toTree();
	
	public abstract ValidNode simplify();
	public abstract void compileTo(FunctionOutput function);
	
	public abstract boolean hasSideEffects();
	
	@Override
	public String toString() {
		return toTree().map(ValidNode::getName).toString();
	}
	
}
