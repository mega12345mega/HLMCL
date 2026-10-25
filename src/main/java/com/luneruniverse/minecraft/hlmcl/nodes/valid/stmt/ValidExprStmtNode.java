package com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt;

import com.luneruniverse.minecraft.hlmcl.ReturnPossibilities;
import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidExprStmtNode extends ValidStmtNode {
	
	private final ValidExprNode<?> expr;
	
	public ValidExprStmtNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> expr) {
		super(syntax, state);
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "expr_stmt";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	public ValidExprStmtNode simplify() {
		return new ValidExprStmtNode(getSyntax(), getState(), expr.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		expr.compileTo(function);
		function.printPopStack();
	}
	
	@Override
	public boolean hasSideEffects() {
		return expr.hasSideEffects();
	}
	
	@Override
	protected ReturnPossibilities calcReturnPossibilities() {
		return ReturnPossibilities.NONE;
	}
	
}
