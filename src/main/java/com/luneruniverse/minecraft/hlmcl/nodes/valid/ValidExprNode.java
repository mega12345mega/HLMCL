package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;
import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.Tag;

public abstract class ValidExprNode<T extends Tag<?>> extends ValidNode {
	
	private Type type;
	private Optional<T> constant;
	
	public ValidExprNode(SyntaxNode<?> syntax, Pointer<FunctionState> state) {
		super(syntax, state);
	}
	
	@Override
	public ValidExprNode<T> simplify() {
		if (isConstant()) {
			return new ValidConstantExprNode<T>(
					getSyntax(),
					getState(),
					getSideEffects().stream().<ValidSideEffectExprNode<?>>map(node -> node.simplify()).toList(),
					getType(),
					getConstant());
		}
		
		return simplifyNonConstant();
	}
	protected abstract ValidExprNode<T> simplifyNonConstant();
	
	@Override
	public boolean hasSideEffects() {
		return !getSideEffects().isEmpty();
	}
	public abstract List<ValidSideEffectExprNode<?>> getSideEffects();
	
	public Type getType() {
		if (type == null)
			type = calcType(getState().copy());
		
		return type;
	}
	
	public boolean isConstant() {
		if (constant == null)
			constant = Optional.ofNullable(calcConstant(getState().copy()));
		
		return constant.isPresent();
	}
	
	public T getConstant() {
		if (constant == null)
			constant = Optional.ofNullable(calcConstant(getState().copy()));
		
		return constant.orElseThrow(AssertionError::new);
	}
	
	public T getConstantOrNull() {
		if (constant == null)
			constant = Optional.ofNullable(calcConstant(getState().copy()));
		
		return constant.orElse(null);
	}
	
	protected abstract Type calcType(Pointer<FunctionState> state);
	protected abstract T calcConstant(Pointer<FunctionState> state);
	
}
