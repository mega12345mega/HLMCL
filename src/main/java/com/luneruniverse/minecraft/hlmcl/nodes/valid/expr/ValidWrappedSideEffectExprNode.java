package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidWrappedSideEffectExprNode<T extends Tag> extends ValidSideEffectExprNode<T> {
	
	private final ValidExprNode<T> expr;
	
	public ValidWrappedSideEffectExprNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<T> expr) {
		super(syntax, state);
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "wrapped_side_effect_expr";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	protected ValidWrappedSideEffectExprNode<T> simplifyNonConstant() {
		return new ValidWrappedSideEffectExprNode<>(getSyntax(), getState(), expr.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		expr.compileTo(function);
	}
	
	@Override
	protected Type calcType() {
		return expr.getType();
	}
	
	@Override
	protected T calcConstant() {
		return expr.getConstantOrNull();
	}
	
}
