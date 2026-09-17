package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class ValidNoOpStmtNode extends ValidStmtNode {
	
	public ValidNoOpStmtNode(SyntaxNode<?> syntax, Pointer<FunctionState> state) {
		super(syntax, state);
	}
	
	@Override
	public String getName() {
		return "no_op_stmt";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this);
	}
	
	@Override
	public ValidNoOpStmtNode simplify() {
		return this;
	}
	
	@Override
	public void compileTo(FunctionOutput function) {}
	
	@Override
	public boolean hasSideEffects() {
		return false;
	}
	
}
