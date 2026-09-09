package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

public class CodeNode extends Node {
	
	private final List<StmtNode> stmts;
	
	public CodeNode(ParserRuleContext ctx, List<StmtNode> stmts) {
		super(ctx);
		this.stmts = stmts;
	}
	
	public List<StmtNode> getStmts() {
		return stmts;
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		boolean valid = true;
		for (StmtNode stmt : stmts)
			valid &= stmt.validate(problems, function);
		return valid;
	}
	
	@Override
	public CodeNode simplify(FunctionOutput function) {
		return new CodeNode(getCtx(), stmts.stream().filter(StmtNode::hasSideEffects).map(stmt -> stmt.simplify(function)).toList());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		for (StmtNode stmt : stmts)
			stmt.compileTo(function);
	}
	
	@Override
	public boolean hasSideEffects() {
		return stmts.stream().anyMatch(StmtNode::hasSideEffects);
	}
	
	@Override
	public List<StmtNode> getSideEffects() {
		return stmts.stream().filter(StmtNode::hasSideEffects).toList();
	}
	
	@Override
	public String toString() {
		return stmts.stream().map(Node::toString).reduce((a, b) -> a + " " + b).map(args -> "(code " + args + ")").orElse("code");
	}
	
}
