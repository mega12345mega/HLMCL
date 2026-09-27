package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.elements.valid.ValidElement;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public abstract class ValidNode extends ValidElement<FunctionOutput> {
	
	public ValidNode(SyntaxNode<?> syntax, FunctionState state) {
		super(syntax, state);
	}
	
	@Override
	public SyntaxNode<?> getSyntax() {
		return (SyntaxNode<?>) super.getSyntax();
	}
	
	@Override
	public FunctionState getState() {
		return (FunctionState) super.getState();
	}
	
	@Override
	public String toString() {
		return toTree().map(ValidNode::getName).toString();
	}
	public abstract String getName();
	public abstract Tree<ValidNode> toTree();
	
	@Override
	public abstract ValidNode simplify();
	@Override
	public abstract void compileTo(FunctionOutput function);
	
	public abstract boolean hasSideEffects();
	
}
