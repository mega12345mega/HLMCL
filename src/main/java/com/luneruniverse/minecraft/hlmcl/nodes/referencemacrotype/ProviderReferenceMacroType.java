package com.luneruniverse.minecraft.hlmcl.nodes.referencemacrotype;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.resolvedreference.ValidProviderResolvedReferenceExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ProviderReferenceMacroType extends ReferenceMacroType {
	
	public static final ProviderReferenceMacroType INSTANCE = new ProviderReferenceMacroType();
	
	private ProviderReferenceMacroType() {}
	
	@Override
	public String toString() {
		return "provider";
	}
	
	@Override
	public boolean validate(ProblemList problems, ValidExprNode<?> expr) {
		if (expr.getType().isAny() || !expr.getType().asPrimitive().isNumber()) {
			problems.addError(expr.getSyntax().getCtx(), "Not a number type: " + expr.getType().getTypeString());
			return false;
		}
		
		if (expr.getType().asPrimitive().isBigNumber()) {
			problems.addError(expr.getSyntax().getCtx(), "Cannot accurately provide number type: " + expr.getType().getTypeString());
			return false;
		}
		
		return true;
	}
	
	@Override
	public void compileUnresolvedTo(MacroOutput macro, ValidExprNode<?> expr) {
		macro.append("{type:storage,storage:\"hlmcl:data\",path:\"");
		macro.appendStackReference(expr);
		macro.append("\"}");
	}
	
	@Override
	public ValidExprNode<?> resolved(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> expr) {
		return new ValidProviderResolvedReferenceExprNode(syntax, state, expr);
	}
	
}
