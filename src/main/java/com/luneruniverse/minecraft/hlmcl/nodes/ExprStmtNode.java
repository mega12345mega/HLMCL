package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.Collections;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

public class ExprStmtNode extends StmtNode {
	
	private final ExprNode expr;
	
	public ExprStmtNode(ParserRuleContext ctx, ExprNode expr) {
		super(ctx);
		this.expr = expr;
	}
	
	public ExprNode getExpr() {
		return expr;
	}
	
	@Override
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		expr.validate(problems, datapack, function);
	}
	
	@Override
	public ExprStmtNode simplify(DatapackOutput datapack, FunctionOutput function) {
		return new ExprStmtNode(getCtx(), expr.simplify(datapack, function));
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		expr.compileTo(problems, datapack, function);
		function.printPopStack();
	}
	
	@Override
	public boolean hasSideEffects() {
		return expr.hasSideEffects();
	}
	
	@Override
	public List<ExprStmtNode> getSideEffects() {
		return hasSideEffects() ? List.of(this) : Collections.emptyList();
	}
	
	@Override
	public String toString() {
		return "(expr_stmt " + expr + ")";
	}
	
}
