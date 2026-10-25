package com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement;

import java.util.List;
import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.path.PathElement;
import com.luneruniverse.minecraft.hlmcl.path.PathTarget;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public abstract class ValidPathElementNode<E extends PathElement> extends ValidNode {
	
	private Optional<E> constant;
	
	public ValidPathElementNode(SyntaxNode<?> syntax, FunctionState state) {
		super(syntax, state);
	}
	
	@Override
	public ValidPathElementNode<E> simplify() {
		if (isConstant()) {
			return new ValidConstantPathElementNode<>(
					getSyntax(),
					getState(),
					getSideEffects().stream().<ValidSideEffectExprNode<?>>map(node -> node.simplify()).toList(),
					getConstant());
		}
		
		return simplifyNonConstant();
	}
	protected abstract ValidPathElementNode<E> simplifyNonConstant();
	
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
	
	public E getConstant() {
		if (constant == null)
			constant = Optional.ofNullable(calcConstant());
		
		return constant.orElseThrow(AssertionError::new);
	}
	
	public E getConstantOrNull() {
		if (constant == null)
			constant = Optional.ofNullable(calcConstant());
		
		return constant.orElse(null);
	}
	
	protected abstract E calcConstant();
	
	public abstract PathTarget getTarget();
	public abstract boolean isRootFilter();
	public abstract boolean isValidArrayPath();
	public abstract boolean requiresDot();
	
}
