package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import java.util.List;
import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.nodes.EntitySelectorLimit;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public abstract class ValidSelectorArgNode extends ValidNode {
	
	private Optional<String> constant;
	
	public ValidSelectorArgNode(SyntaxNode<?> syntax, FunctionState state) {
		super(syntax, state);
	}
	
	@Override
	public ValidSelectorArgNode simplify() {
		if (isConstant()) {
			return new ValidConstantSelectorArgNode(
					getSyntax(),
					getState(),
					getSideEffects().stream().<ValidSideEffectExprNode<?>>map(node -> node.simplify()).toList(),
					getConstant());
		}
		
		return simplifyNonConstant();
	}
	public abstract ValidSelectorArgNode simplifyNonConstant();
	
	@Override
	public boolean hasSideEffects() {
		return !getSideEffects().isEmpty();
	}
	public abstract List<ValidSideEffectExprNode<?>> getSideEffects();
	
	public boolean isConstant() {
		if (constant == null)
			constant = Optional.ofNullable(calcConstant());
		
		return constant.isPresent();
	}
	
	public String getConstant() {
		if (constant == null)
			constant = Optional.ofNullable(calcConstant());
		
		return constant.orElseThrow(AssertionError::new);
	}
	
	public String getConstantOrNull() {
		if (constant == null)
			constant = Optional.ofNullable(calcConstant());
		
		return constant.orElse(null);
	}
	
	protected abstract String calcConstant();
	
	public abstract EntitySelectorLimit getEntityLimit();
	
}
