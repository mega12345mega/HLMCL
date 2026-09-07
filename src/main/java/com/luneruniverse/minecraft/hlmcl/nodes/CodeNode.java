package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.ProblemList;

public class CodeNode extends Node {
	
	private final List<StmtNode> stmts;
	
	public CodeNode(ParserRuleContext context, List<StmtNode> stmts) {
		super(context);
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
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		for (StmtNode stmt : stmts)
			stmt.compileTo(problems, datapack, function);
	}
	
	@Override
	public String toString() {
		return stmts.stream().map(Node::toString).reduce((a, b) -> a + " " + b).map(args -> "(code " + args + ")").orElse("code");
	}
	
}
