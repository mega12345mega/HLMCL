package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxExprStmtNode extends SyntaxStmtNode<ValidExprStmtNode> {
	
	private final SyntaxExprNode<?> expr;
	
	public SyntaxExprStmtNode(ParserRuleContext ctx, SyntaxExprNode<?> expr) {
		super(ctx);
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "expr_stmt";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	public ValidExprStmtNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> expr = this.expr.validate(problems, state);
		if (expr == null)
			return null;
		
		return new ValidExprStmtNode(this, state.get(), expr);
	}
	
}
