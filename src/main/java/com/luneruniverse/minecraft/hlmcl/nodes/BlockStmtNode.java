package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

public class BlockStmtNode extends StmtNode {
	
	private final CodeNode code;
	
	public BlockStmtNode(ParserRuleContext ctx, CodeNode code) {
		super(ctx);
		this.code = code;
	}
	
	public CodeNode getCode() {
		return code;
	}
	
	@Override
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		code.validate(problems, datapack, function);
	}
	
	@Override
	public BlockStmtNode simplify(DatapackOutput datapack, FunctionOutput function) {
		return new BlockStmtNode(getCtx(), code.simplify(datapack, function));
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		code.compileTo(problems, datapack, function);
	}
	
	@Override
	public boolean hasSideEffects() {
		return code.hasSideEffects();
	}
	
	@Override
	public List<StmtNode> getSideEffects() {
		return code.getSideEffects();
	}
	
	@Override
	public String toString() {
		return "(block_stmt " + code + ")";
	}
	
}
