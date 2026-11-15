package com.luneruniverse.minecraft.hlmcl.nodes.referencemacrotype;

import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

public abstract class ReferenceMacroType {
	
	@Override
	public abstract String toString();
	
	public abstract boolean validate(ProblemList problems, ValidExprNode<?> expr);
	
	public abstract void compileUnresolvedTo(MacroOutput macro, ValidExprNode<?> expr);
	
	// TODO resolved reference macros
//	public abstract ValidExprNode<?> resolved(ValidExprNode<?> expr);
	
}
