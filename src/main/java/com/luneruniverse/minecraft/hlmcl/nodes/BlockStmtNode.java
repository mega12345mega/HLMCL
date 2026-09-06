package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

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
	public String toString() {
		return "(block_stmt " + code + ")";
	}
	
}
