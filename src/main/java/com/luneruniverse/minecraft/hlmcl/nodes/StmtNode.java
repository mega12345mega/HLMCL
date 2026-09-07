package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;

public abstract class StmtNode extends Node {
	
	public StmtNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
	@Override
	public abstract StmtNode simplify(DatapackOutput datapack, FunctionOutput function);
	
}
