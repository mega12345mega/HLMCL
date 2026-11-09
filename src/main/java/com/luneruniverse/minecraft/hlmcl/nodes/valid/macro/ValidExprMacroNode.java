package com.luneruniverse.minecraft.hlmcl.nodes.valid.macro;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.ExprMacroType;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidExprMacroNode extends ValidMacroNode {
	
	private final ExprMacroType type;
	private final ValidExprNode<?> expr;
	
	public ValidExprMacroNode(SyntaxNode<?> syntax, FunctionState state, ExprMacroType type, ValidExprNode<?> expr) {
		super(syntax, state, false);
		this.type = type;
		this.expr = expr;
	}
	
	@Override
	public String getDefaultName() {
		return "expr_macro_node:" + type;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	protected ValidExprMacroNode simplifyNonConstant() {
		return new ValidExprMacroNode(getSyntax(), getState(), type, expr.simplify());
	}
	
	@Override
	public void compileTo(MacroOutput macro, boolean inlineConstants, boolean calcConstant) {
		macro.appendExprMacroArg(expr, type, inlineConstants);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return expr.getSideEffects();
	}
	
}
