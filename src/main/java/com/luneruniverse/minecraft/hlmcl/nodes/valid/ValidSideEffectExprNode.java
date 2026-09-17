package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

import io.github.ensgijs.nbt.tag.Tag;

public abstract class ValidSideEffectExprNode<T extends Tag<?>> extends ValidExprNode<T> {
	
	public ValidSideEffectExprNode(SyntaxNode<?> syntax, Pointer<FunctionState> state) {
		super(syntax, state);
	}
	
	@Override
	public ValidSideEffectExprNode<T> simplify() {
		return simplifyNonConstant();
	}
	@Override
	protected abstract ValidSideEffectExprNode<T> simplifyNonConstant();
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return List.of(this);
	}
	
}
