package com.luneruniverse.minecraft.hlmcl.nodes.valid.macro;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.ExprMacroType;
import com.luneruniverse.minecraft.hlmcl.nodes.referencemacrotype.ReferenceMacroType;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidExprUnresolvedReferenceMacroNode extends ValidMacroNode {
	
	private final ExprMacroType escapeType;
	private final ReferenceMacroType refType;
	private final ValidExprNode<?> expr;
	
	public ValidExprUnresolvedReferenceMacroNode(SyntaxNode<?> syntax, FunctionState state, ExprMacroType escapeType, ReferenceMacroType refType, ValidExprNode<?> expr) {
		super(syntax, state, false);
		this.escapeType = escapeType;
		this.refType = refType;
		this.expr = expr;
	}
	
	@Override
	protected String getDefaultName() {
		return "expr_reference_macro:" + escapeType + ":" + refType;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	protected ValidExprUnresolvedReferenceMacroNode simplifyNonConstant() {
		return new ValidExprUnresolvedReferenceMacroNode(getSyntax(), getState(), escapeType, refType, expr.simplify());
	}
	
	@Override
	protected void compileTo(MacroOutput macro, boolean inlineConstants, boolean calcConstant) {
		refType.compileUnresolvedTo(macro, expr);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return expr.getSideEffects();
	}
	
}
