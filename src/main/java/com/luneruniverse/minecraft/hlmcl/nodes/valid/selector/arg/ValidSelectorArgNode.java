package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import com.luneruniverse.minecraft.hlmcl.nodes.EntitySelectorLimit;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.macro.ValidMacroNode;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public abstract class ValidSelectorArgNode extends ValidMacroNode {
	
	public ValidSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, boolean inlineConstants) {
		super(syntax, state, inlineConstants);
	}
	
	@Override
	public ValidSelectorArgNode simplify() {
		if (isConstant(false) && isConstant(true)) {
			return new ValidConstantSelectorArgNode(
					getSyntax(),
					getState(),
					getSideEffects().stream().<ValidSideEffectExprNode<?>>map(node -> node.simplify()).toList(),
					getConstant(false),
					getConstant(true));
		}
		
		return simplifyNonConstant();
	}
	@Override
	protected abstract ValidSelectorArgNode simplifyNonConstant();
	
	public abstract EntitySelectorLimit getEntityLimit();
	
}
