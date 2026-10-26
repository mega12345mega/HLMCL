package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.SNBTForm;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidConstantExprNode<T extends Tag> extends ValidExprNode<T> {
	
	private final List<ValidSideEffectExprNode<?>> sideEffects;
	private final Type type;
	private final T value;
	
	public ValidConstantExprNode(SyntaxNode<?> syntax, FunctionState state, List<ValidSideEffectExprNode<?>> sideEffects, Type type, T value) {
		super(syntax, state);
		this.sideEffects = sideEffects;
		this.type = type;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "constant_expr:" + type.getTypeString() + ":" + value;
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
		
		function.println("data modify storage hlmcl:data stack append value " + value.toString(SNBTForm.MINIMIZED));
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return sideEffects;
	}
	
	@Override
	public Type calcType() {
		return type;
	}
	
	@Override
	public T calcConstant() {
		return value;
	}
	
}
