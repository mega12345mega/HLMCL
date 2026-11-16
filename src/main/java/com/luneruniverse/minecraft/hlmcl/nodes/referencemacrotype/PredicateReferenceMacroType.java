package com.luneruniverse.minecraft.hlmcl.nodes.referencemacrotype;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.resolvedreference.ValidPredicateResolvedReferenceExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class PredicateReferenceMacroType extends ReferenceMacroType {
	
	public static final PredicateReferenceMacroType INSTANCE = new PredicateReferenceMacroType();
	
	private PredicateReferenceMacroType() {}
	
	@Override
	public String toString() {
		return "predicate";
	}
	
	@Override
	public boolean validate(ProblemList problems, ValidExprNode<?> expr) {
		if (expr.getType().isAny() || expr.getType().asPrimitive() != PrimitiveType.BOOL) {
			problems.addError(expr.getSyntax().getCtx(), "Not a bool: " + expr.getType().getTypeString());
			return false;
		}
		
		return true;
	}
	
	@Override
	public void compileUnresolvedTo(MacroOutput macro, ValidExprNode<?> expr) {
		macro.append("{type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"");
		macro.appendStackReference(expr);
		macro.append("\"},test:1}");
	}
	
	@Override
	public ValidExprNode<?> resolved(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> expr) {
		return new ValidPredicateResolvedReferenceExprNode(syntax, state, expr);
	}
	
}
