package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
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
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		for (StmtNode stmt : stmts)
			stmt.validate(problems, datapack, function);
	}
	
	@Override
	public CodeNode simplify(DatapackOutput datapack, FunctionOutput function) {
		return new CodeNode(getCtx(), stmts.stream().filter(StmtNode::hasSideEffects).map(stmt -> stmt.simplify(datapack, function)).toList());
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		for (StmtNode stmt : stmts)
			stmt.compileTo(problems, datapack, function);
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
