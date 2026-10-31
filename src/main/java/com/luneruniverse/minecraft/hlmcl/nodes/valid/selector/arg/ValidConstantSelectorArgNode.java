package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidConstantSelectorArgNode extends ValidSelectorArgNode {
	
	private final List<ValidSideEffectExprNode<?>> sideEffects;
	private final String value;
	
	public ValidConstantSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, List<ValidSideEffectExprNode<?>> sideEffects, String value) {
		super(syntax, state);
		this.sideEffects = sideEffects;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "constant_selector_arg:" + value;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, sideEffects.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	public ValidSelectorArgNode simplifyNonConstant() {
		throw new AssertionError();
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		for (ValidSideEffectExprNode<?> sideEffect : sideEffects)
			function.getMacro().appendSideEffect(sideEffect);
		
		function.getMacro().append(value);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return sideEffects;
	}
	
	@Override
	protected String calcConstant() {
		return value;
	}
	
}
