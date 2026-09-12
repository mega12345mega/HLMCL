package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.Collections;
import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class ValidExprStmtNode extends ValidStmtNode {
	
	private final ValidExprNode<?> expr;
	
	public ValidExprStmtNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state, ValidExprNode<?> expr) {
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
	public List<ValidExprStmtNode> getSideEffects() {
		return expr.getSideEffects().isEmpty() ? Collections.emptyList() : List.of(this);
	}
	
}
