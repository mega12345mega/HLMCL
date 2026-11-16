package com.luneruniverse.minecraft.hlmcl.nodes.referencemacrotype;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.resolvedreference.ValidTextResolvedReferenceExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class PlainTextReferenceMacroType extends ReferenceMacroType {
	
	public static final PlainTextReferenceMacroType INSTANCE = new PlainTextReferenceMacroType();
	
	private PlainTextReferenceMacroType() {}
	
	@Override
	public String toString() {
		return "ptext";
	}
	
	@Override
	public boolean validate(ProblemList problems, ValidExprNode<?> expr) {
		return true;
	}
	
	@Override
	public void compileUnresolvedTo(MacroOutput macro, ValidExprNode<?> expr) {
		macro.append("{storage:\"hlmcl:data\",nbt:\"");
		macro.appendStackReference(expr);
		macro.append("\",plain:1b}");
	}
	
	@Override
	public ValidExprNode<?> resolved(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> expr) {
		return new ValidTextResolvedReferenceExprNode(syntax, state, ValidTextResolvedReferenceExprNode.TextType.PLAIN, expr);
	}
	
}
