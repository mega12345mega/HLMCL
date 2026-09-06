package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.ProblemList;

public class BlockStmtNode extends StmtNode {
	
	private final CodeNode code;
	
	public BlockStmtNode(ParserRuleContext context, CodeNode code) {
		super(context);
		this.code = code;
	}
	
	public CodeNode getCode() {
		return code;
	}
	
	@Override
	public void validate(ProblemList problems) {
		code.validate(problems);
	}
	
	@Override
	public String toString() {
		return "(block_stmt " + code + ")";
	}
	
}
