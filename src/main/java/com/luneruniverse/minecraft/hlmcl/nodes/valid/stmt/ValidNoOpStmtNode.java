package com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt;

import com.luneruniverse.minecraft.hlmcl.ReturnPossibilities;
import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidNoOpStmtNode extends ValidStmtNode {
	
	public ValidNoOpStmtNode(SyntaxNode<?> syntax, FunctionState state) {
		super(syntax, state);
	}
	
	@Override
	public Tree toTree() {
		return Tree.builder("no_op_stmt").build();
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
	
	@Override
	protected ReturnPossibilities calcReturnPossibilities() {
		return ReturnPossibilities.NONE;
	}
	
}
