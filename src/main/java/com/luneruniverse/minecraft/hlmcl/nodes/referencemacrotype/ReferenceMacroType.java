package com.luneruniverse.minecraft.hlmcl.nodes.referencemacrotype;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public abstract class ReferenceMacroType {
	
	@Override
	public abstract String toString();
	
	public abstract boolean validate(ProblemList problems, ValidExprNode<?> expr);
	
	public abstract void compileUnresolvedTo(MacroOutput macro, ValidExprNode<?> expr);
	
	public abstract ValidExprNode<?> resolved(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> expr);
	
}
