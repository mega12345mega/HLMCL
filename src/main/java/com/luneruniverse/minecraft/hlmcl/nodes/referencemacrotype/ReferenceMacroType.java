package com.luneruniverse.minecraft.hlmcl.nodes.referencemacrotype;

import org.antlr.v4.runtime.Token;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public abstract class ReferenceMacroType {
	
	public static ReferenceMacroType parseReferenceType(Token name, ProblemList problems) {
		return switch (name.getText()) {
			case "text" -> TextReferenceMacroType.INSTANCE;
			case "ptext" -> PlainTextReferenceMacroType.INSTANCE;
			case "itext" -> InterpretTextReferenceMacroType.INSTANCE;
			case "provider" -> ProviderReferenceMacroType.INSTANCE;
			case "predicate" -> PredicateReferenceMacroType.INSTANCE;
			default -> {
				problems.addError(name, "Invalid reference type; expected 'text', 'ptext', 'itext', 'provider', or 'predicate'");
				yield TextReferenceMacroType.INSTANCE;
			}
		};
	}
	
	@Override
	public abstract String toString();
	
	public abstract boolean validate(ProblemList problems, ValidExprNode<?> expr);
	
	public abstract void compileUnresolvedTo(MacroOutput macro, ValidExprNode<?> expr);
	
	public abstract ValidExprNode<?> resolved(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> expr);
	
}
