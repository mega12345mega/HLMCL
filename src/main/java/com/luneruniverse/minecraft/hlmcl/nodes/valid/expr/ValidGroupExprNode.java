package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidGroupExprNode<T extends Tag> extends ValidExprNode<T> {
	
	private final List<ValidSideEffectExprNode<?>> sideEffects;
	private final ValidExprNode<T> expr;
	
	public ValidGroupExprNode(SyntaxNode<?> syntax, FunctionState state, List<ValidSideEffectExprNode<?>> sideEffects, ValidExprNode<T> expr) {
		super(syntax, state);
		this.sideEffects = sideEffects;
		this.expr = expr;
	}
	
	@Override
	public Tree toTree() {
		return Tree.builder("group_expr")
				.children("side_effect", sideEffects)
				.child("expr", expr)
				.build();
	}
	
	@Override
	protected ValidGroupExprNode<T> simplifyNonConstant() {
		return new ValidGroupExprNode<>(
				getSyntax(),
				getState(),
				sideEffects.stream().<ValidSideEffectExprNode<?>>map(ValidSideEffectExprNode::simplify).toList(),
				expr.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		for (ValidSideEffectExprNode<?> sideEffect : sideEffects) {
			sideEffect.compileTo(function);
			function.printPopStack();
		}
		
		expr.compileTo(function);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return sideEffects;
	}
	
	@Override
	public Type calcType() {
		return expr.getType();
	}
	
	@Override
	public T calcConstant() {
		return expr.getConstantOrNull();
	}
	
}
