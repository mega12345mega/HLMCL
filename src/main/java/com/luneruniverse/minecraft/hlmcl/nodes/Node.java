package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

public abstract class Node {
	
	private final ParserRuleContext ctx;
	
	public Node(ParserRuleContext ctx) {
		this.ctx = ctx;
	}
	
	public ParserRuleContext getCtx() {
		return ctx;
	}
	
	public abstract void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function);
	public abstract Node simplify(DatapackOutput datapack, FunctionOutput function);
	public abstract void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function);
	
	public abstract boolean hasSideEffects();
	public abstract List<? extends Node> getSideEffects();
	
	@Override
	public abstract String toString();
	
}
