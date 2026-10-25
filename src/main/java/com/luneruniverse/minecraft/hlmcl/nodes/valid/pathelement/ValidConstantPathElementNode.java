package com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.PathElement;
import com.luneruniverse.minecraft.hlmcl.path.PathTarget;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidConstantPathElementNode<E extends PathElement> extends ValidPathElementNode<E> {
	
	private final List<ValidSideEffectExprNode<?>> sideEffects;
	private final E value;
	
	public ValidConstantPathElementNode(SyntaxNode<?> syntax, FunctionState state, List<ValidSideEffectExprNode<?>> sideEffects, E value) {
		super(syntax, state);
		this.sideEffects = sideEffects;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "constant_path_element:" + value;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, sideEffects.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	protected ValidPathElementNode<E> simplifyNonConstant() {
		throw new AssertionError();
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		for (ValidSideEffectExprNode<?> sideEffect : sideEffects)
			function.getMacro().appendSideEffect(sideEffect);
		
		function.getMacro().append(value.toString());
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return sideEffects;
	}
	
	@Override
	protected E calcConstant() {
		return value;
	}
	
	@Override
	public PathTarget getTarget() {
		return value.getTarget();
	}
	
	@Override
	public boolean isRootFilter() {
		return value.isRootFilter();
	}
	
	@Override
	public boolean isValidArrayPath() {
		return value.isValidArrayPath();
	}
	
	@Override
	public boolean requiresDot() {
		return value.requiresDot();
	}
	
}
