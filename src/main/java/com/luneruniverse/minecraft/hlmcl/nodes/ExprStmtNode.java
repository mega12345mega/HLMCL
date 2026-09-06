package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.ProblemList;

public class ExprStmtNode extends StmtNode {
	
	private final ExprNode expr;
	
	public ExprStmtNode(ParserRuleContext context, ExprNode expr) {
		super(context);
		this.expr = expr;
	}
	
	public ExprNode getExpr() {
		return expr;
	}
	
	@Override
	public void validate(ProblemList problems) {
		expr.validate(problems);
	}
	
	@Override
	public String toString() {
		return "(expr_stmt " + expr + ")";
	}
	
}
