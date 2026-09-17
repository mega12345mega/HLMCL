package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.Tag;

public class ValidGroupExprNode<T extends Tag<?>> extends ValidExprNode<T> {
	
	private final List<ValidSideEffectExprNode<?>> sideEffects;
	private final ValidExprNode<T> expr;
	
	public ValidGroupExprNode(SyntaxNode<?> syntax, Pointer<FunctionState> state, List<ValidSideEffectExprNode<?>> sideEffects, ValidExprNode<T> expr) {
		super(syntax, state);
		this.sideEffects = sideEffects;
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "dynamic_expr";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, Stream.concat(sideEffects.stream(), Stream.of(expr)).map(ValidNode::toTree).toList());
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
	public Type calcType(Pointer<FunctionState> state) {
		return expr.getType();
	}
	
	@Override
	public T calcConstant(Pointer<FunctionState> state) {
		return expr.getConstantOrNull();
	}
	
}
