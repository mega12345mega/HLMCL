package com.luneruniverse.minecraft.hlmcl.globals.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.globals.GlobalList;
import com.luneruniverse.minecraft.hlmcl.globals.VariableGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.valid.ValidVariableGlobal;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

public class SyntaxVariableGlobal extends SyntaxGlobal<ValidVariableGlobal, VariableGlobal> {
	
	public SyntaxVariableGlobal(ParserRuleContext ctx, VariableGlobal global) {
		super(ctx, global);
	}
	
	@Override
	public String toString() {
		return getGlobal().toString();
	}
	
	@Override
	public ValidVariableGlobal validate(ProblemList problems, GlobalList state) {
		return new ValidVariableGlobal(this, state, getGlobal());
	}
	
}
