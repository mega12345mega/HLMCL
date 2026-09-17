package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;
import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.Tag;

public abstract class ValidExprNode<T extends Tag<?>> extends ValidNode {
	
	private Type type;
	private Optional<T> constant;
	
	public ValidExprNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state) {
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
			type = calcType(getState().branch());
		
		return type;
	}
	
	public boolean isConstant() {
		if (constant == null)
			constant = Optional.ofNullable(calcConstant(getState().branch()));
		
		return constant.isPresent();
	}
	
	public T getConstant() {
		if (constant == null)
			constant = Optional.ofNullable(calcConstant(getState().branch()));
		
		return constant.orElseThrow(AssertionError::new);
	}
	
	protected abstract Type calcType(Pointer<LocalVarState> state);
	protected abstract T calcConstant(Pointer<LocalVarState> state);
	
}
