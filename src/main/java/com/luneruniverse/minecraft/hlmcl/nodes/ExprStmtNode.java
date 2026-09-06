package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.RuleContext;

public class ExprStmtNode extends StmtNode {
	
	private final ExprNode expr;
	
	public ExprStmtNode(RuleContext context, ExprNode expr) {
		super(context);
		this.expr = expr;
	}
	
	public ExprNode getExpr() {
		return expr;
	}
	
	@Override
	public String toString() {
		return "(expr_stmt " + expr + ")";
	}
	
}
