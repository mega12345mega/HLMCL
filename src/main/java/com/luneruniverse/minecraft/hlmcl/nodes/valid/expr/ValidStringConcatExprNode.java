package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.List;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidStringConcatExprNode extends ValidExprNode<StringTag> {
	
	private final ValidExprNode<?> leftExpr;
	private final ValidExprNode<?> rightExpr;
	
	public ValidStringConcatExprNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> leftExpr, ValidExprNode<?> rightExpr) {
		super(syntax, state);
		this.leftExpr = leftExpr;
		this.rightExpr = rightExpr;
	}
	
	@Override
	public String getName() {
		return "string_concat_expr";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, leftExpr.toTree(), rightExpr.toTree());
	}
	
	@Override
	protected ValidStringConcatExprNode simplifyNonConstant() {
		return new ValidStringConcatExprNode(getSyntax(), getState(), leftExpr.simplify(), rightExpr.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		leftExpr.compileTo(function);
		rightExpr.compileTo(function);
		
		boolean leftString = !leftExpr.getType().isAny() && leftExpr.getType().asPrimitive().isLikeString();
		boolean rightString = !rightExpr.getType().isAny() && rightExpr.getType().asPrimitive().isLikeString();
		
		if (leftString && rightString) {
			function.printInternalFunction("stack/concat");
			return;
		} else if (leftString) {
			if (rightExpr.getType().isAny() || rightExpr.getType().asPrimitive() == PrimitiveType.LIST || rightExpr.getType().asPrimitive() == PrimitiveType.COMPOUND) {
				function.printInternalFunction("stack/complex_to_string");
				function.printInternalFunction("stack/concat");
				return;
			}
			function.printInternalFunction("stack/concat_string_basic");
			return;
		} else if (rightString) {
			if (leftExpr.getType().isAny() || leftExpr.getType().asPrimitive() == PrimitiveType.LIST || leftExpr.getType().asPrimitive() == PrimitiveType.COMPOUND) {
				function.println("data modify storage hlmcl:data stack append from storage hlmcl:data stack[-2]");
				function.printInternalFunction("stack/complex_to_string");
				function.println("data modify storage hlmcl:data stack[-3] set from storage hlmcl:data stack[-1]");
				function.printPopStack();
				function.printInternalFunction("stack/concat");
				return;
			}
			function.printInternalFunction("stack/concat_basic_string");
			return;
		}
		
		throw new AssertionError();
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return Stream.concat(leftExpr.getSideEffects().stream(), rightExpr.getSideEffects().stream()).toList();
	}
	
	@Override
	public Type calcType() {
		return PrimitiveType.STRING;
	}
	
	@Override
	public StringTag calcConstant() {
		if (!(leftExpr.isConstant() && rightExpr.isConstant()))
			return null;
		
		Tag leftTag = leftExpr.getConstant();
		Tag rightTag = rightExpr.getConstant();
		
		boolean leftString = !leftExpr.getType().isAny() && leftExpr.getType().asPrimitive().isLikeString();
		boolean rightString = !rightExpr.getType().isAny() && rightExpr.getType().asPrimitive().isLikeString();
		
		if (leftString && rightString)
			return new StringTag(leftTag.asStringTag().getValue() + rightTag.asStringTag().getValue());
		if (leftString)
			return new StringTag(leftTag.asStringTag().getValue() + Util.castToString(rightExpr.getType(), rightTag));
		if (rightString)
			return new StringTag(Util.castToString(leftExpr.getType(), leftTag) + rightTag.asStringTag().getValue());
		
		throw new AssertionError();
	}
	
}
