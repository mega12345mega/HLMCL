package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.Collections;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

public class RootNode extends Node {
	
	private final CodeNode code;
	
	public RootNode(ParserRuleContext ctx, CodeNode code) {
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
	public RootNode simplify(DatapackOutput datapack, FunctionOutput function) {
		return new RootNode(getCtx(), code.simplify(datapack, function));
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
	public List<RootNode> getSideEffects() {
		return hasSideEffects() ? List.of(this) : Collections.emptyList();
	}
	
	@Override
	public String toString() {
		return "(root " + code + ")";
	}
	
}
