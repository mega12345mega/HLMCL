package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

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
	public String toString() {
		return stmts.stream().map(Node::toString).reduce((a, b) -> a + " " + b).map(args -> "(code " + args + ")").orElse("code");
	}
	
}
