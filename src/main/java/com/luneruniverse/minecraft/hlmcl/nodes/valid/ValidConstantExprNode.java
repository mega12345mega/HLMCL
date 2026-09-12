package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.Tag;

public class ValidConstantExprNode<T extends Tag<?>> extends ValidExprNode<T> {
	
	private final List<? extends ValidSideEffectExprNode<?>> sideEffects;
	private final Type type;
	private final T value;
	
	public ValidConstantExprNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state, List<? extends ValidSideEffectExprNode<?>> sideEffects, Type type, T value) {
		super(syntax, state);
		this.sideEffects = sideEffects;
		this.type = type;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "constant_expr:" + type.getTypeString() + ":" + Util.toSNBT(value);
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, sideEffects.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	protected ValidConstantExprNode<T> simplifyNonConstant() {
		throw new AssertionError();
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		for (ValidSideEffectExprNode<?> sideEffect : sideEffects) {
			sideEffect.compileTo(function);
			function.printPopStack();
		}
		
		function.println("data modify storage hlmcl:data stack append value " + Util.toSNBT(value));
	}
	
	@Override
	public List<? extends ValidSideEffectExprNode<?>> getSideEffects() {
		return sideEffects;
	}
	
	@Override
	public Type calcType(Pointer<LocalVarState> state) {
		return type;
	}
	
	@Override
	public T calcConstant(Pointer<LocalVarState> state) {
		return value;
	}
	
}
