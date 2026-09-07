package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.ProblemList;

public class RootNode extends Node {
	
	private final CodeNode code;
	
	public RootNode(ParserRuleContext context, CodeNode code) {
		super(context);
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
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		code.compileTo(problems, datapack, function);
	}
	
	@Override
	public String toString() {
		return "(root " + code + ")";
	}
	
}
