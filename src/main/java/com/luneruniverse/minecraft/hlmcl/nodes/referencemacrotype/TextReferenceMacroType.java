package com.luneruniverse.minecraft.hlmcl.nodes.referencemacrotype;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.resolvedreference.ValidTextResolvedReferenceExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class TextReferenceMacroType extends ReferenceMacroType {
	
	public static final TextReferenceMacroType INSTANCE = new TextReferenceMacroType();
	
	private TextReferenceMacroType() {}
	
	@Override
	public String toString() {
		return "text";
	}
	
	@Override
	public boolean validate(ProblemList problems, ValidExprNode<?> expr) {
		return true;
	}
	
	@Override
	public void compileUnresolvedTo(MacroOutput macro, ValidExprNode<?> expr) {
		macro.append("{storage:\"hlmcl:data\",nbt:\"");
		macro.appendStackReference(expr);
		macro.append("\"}");
	}
	
	@Override
	public ValidExprNode<?> resolved(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> expr) {
		return new ValidTextResolvedReferenceExprNode(syntax, state, ValidTextResolvedReferenceExprNode.TextType.NORMAL, expr);
	}
	
}
