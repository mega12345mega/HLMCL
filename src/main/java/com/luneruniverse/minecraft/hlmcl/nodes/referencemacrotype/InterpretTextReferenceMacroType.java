package com.luneruniverse.minecraft.hlmcl.nodes.referencemacrotype;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.resolvedreference.ValidTextResolvedReferenceExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class InterpretTextReferenceMacroType extends ReferenceMacroType {
	
	public static final InterpretTextReferenceMacroType INSTANCE = new InterpretTextReferenceMacroType();
	
	private InterpretTextReferenceMacroType() {}
	
	@Override
	public String toString() {
		return "itext";
	}
	
	@Override
	public boolean validate(ProblemList problems, ValidExprNode<?> expr) {
		if (expr.getType().isAny())
			return true;
		
		PrimitiveType exprType = expr.getType().asPrimitive();
		if (exprType != PrimitiveType.STRING && exprType != PrimitiveType.LIST && exprType != PrimitiveType.COMPOUND) {
			problems.addError(expr.getSyntax().getCtx(), "Not a string, list, or compound: " + expr.getType().getTypeString());
			return false;
		}
		
		return true;
	}
	
	@Override
	public void compileUnresolvedTo(MacroOutput macro, ValidExprNode<?> expr) {
		macro.append("{storage:\"hlmcl:data\",nbt:\"");
		macro.appendStackReference(expr);
		macro.append("\",interpret:1b}");
	}
	
	@Override
	public ValidExprNode<?> resolved(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> expr) {
		return new ValidTextResolvedReferenceExprNode(syntax, state, ValidTextResolvedReferenceExprNode.TextType.INTERPRET, expr);
	}
	
}
