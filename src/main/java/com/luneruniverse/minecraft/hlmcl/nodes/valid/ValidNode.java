package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public abstract class ValidNode {
	
	private final SyntaxNode<?> syntax;
	private final Pointer<LocalVarState> state;
	
	public ValidNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state) {
		this.syntax = syntax;
		this.state = state.branch();
	}
	
	public SyntaxNode<?> getSyntax() {
		return syntax;
	}
	
	public Pointer<LocalVarState> getState() {
		return state;
	}
	
	public abstract String getName();
	public abstract Tree<ValidNode> toTree();
	
	public abstract ValidNode simplify();
	public abstract void compileTo(FunctionOutput function);
	
	public abstract List<? extends ValidNode> getSideEffects();
	
	@Override
	public String toString() {
		return toTree().map(ValidNode::getName).toString();
	}
	
}
