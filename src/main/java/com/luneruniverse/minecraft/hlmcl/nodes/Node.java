package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.ProblemList;

public abstract class Node {
	
	private final ParserRuleContext context;
	
	public Node(ParserRuleContext context) {
		this.context = context;
	}
	
	public ParserRuleContext getContext() {
		return context;
	}
	
	public abstract void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function);
	public abstract void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function);
	
	@Override
	public abstract String toString();
	
}
