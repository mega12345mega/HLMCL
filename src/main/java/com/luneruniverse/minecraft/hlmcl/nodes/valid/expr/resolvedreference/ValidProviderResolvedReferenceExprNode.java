package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.resolvedreference;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidProviderResolvedReferenceExprNode extends ValidExprNode<StringTag> {
	
	private final ValidExprNode<?> expr;
	
	public ValidProviderResolvedReferenceExprNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> expr) {
		super(syntax, state);
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "provider_resolved_reference_expr";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	protected ValidProviderResolvedReferenceExprNode simplifyNonConstant() {
		return new ValidProviderResolvedReferenceExprNode(getSyntax(), getState(), expr.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		expr.compileTo(function);
		
		if (expr.getType().asPrimitive().isLikeInt())
			function.printInternalFunction("stack/basic_to_string");
		else
			function.printInternalFunction("stack/concat_basic_f");
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return expr.getSideEffects();
	}
	
	@Override
	protected Type calcType() {
		return PrimitiveType.STRING;
	}
	
	@Override
	protected StringTag calcConstant() {
		if (!expr.isConstant())
			return null;
		
		return new StringTag(Util.toMacroString(expr.getConstant()) + (expr.getType().asPrimitive().isLikeInt() ? "" : "f"));
	}
	
}
