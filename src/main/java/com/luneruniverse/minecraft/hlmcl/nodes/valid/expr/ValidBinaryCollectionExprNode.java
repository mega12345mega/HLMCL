package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.List;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.AbstractListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.BinaryCollectionOperator;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidBinaryCollectionExprNode extends ValidExprNode<Tag> {
	
	private final BinaryCollectionOperator op;
	private final ValidExprNode<?> leftExpr;
	private final ValidExprNode<?> rightExpr;
	private final boolean inlineConstants;
	
	private ValidBinaryCollectionExprNode(SyntaxNode<?> syntax, FunctionState state, BinaryCollectionOperator op, ValidExprNode<?> leftExpr, ValidExprNode<?> rightExpr, boolean inlineConstants) {
		super(syntax, state);
		this.op = op;
		this.leftExpr = leftExpr;
		this.rightExpr = rightExpr;
		this.inlineConstants = inlineConstants;
	}
	public ValidBinaryCollectionExprNode(SyntaxNode<?> syntax, FunctionState state, BinaryCollectionOperator op, ValidExprNode<?> leftExpr, ValidExprNode<?> rightExpr) {
		this(syntax, state, op, leftExpr, rightExpr, false);
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + "binary_collection_expr:" + op;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, leftExpr.toTree(), rightExpr.toTree());
	}
	
	@Override
	protected ValidBinaryCollectionExprNode simplifyNonConstant() {
		return new ValidBinaryCollectionExprNode(getSyntax(), getState(), op, leftExpr.simplify(), rightExpr.simplify(), true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		leftExpr.compileTo(function);
		
		switch (op) {
			case ADD -> {
				rightExpr.compileTo(function);
				
				if (leftExpr.getType().asPrimitive().isLikeList())
					function.println("data modify storage hlmcl:data stack[-2] append from storage hlmcl:data stack[-1][]");
				else
					function.println("data modify storage hlmcl:data stack[-2] merge from storage hlmcl:data stack[-1]");
				
				function.printPopStack();
			}
			case LIST_APPEND -> {
				rightExpr.compileTo(function);
				function.println("data modify storage hlmcl:data stack[-2] append from storage hlmcl:data stack[-1]");
				function.printPopStack();
			}
			case LIST_REMOVE_VALUE -> {
				rightExpr.compileTo(function);
				function.printInternalFunction("stack/remove_list_value", leftExpr.getType().asPrimitive().newDefaultTag().toString());
			}
			case REMOVE_KEY -> {
				function.pushRawMacro();
				function.getMacro().append("data remove storage hlmcl:data stack[-1]");
				if (leftExpr.getType().asPrimitive().isLikeList()) {
					function.getMacro().append("[");
					function.getMacro().appendArg(rightExpr, inlineConstants);
					function.getMacro().append("]");
				} else {
					function.getMacro().append(".");
					function.getMacro().appendQuotedStringArg(rightExpr, inlineConstants);
				}
				function.popMacro();
			}
		}
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return Stream.concat(leftExpr.getSideEffects().stream(), rightExpr.getSideEffects().stream()).toList();
	}
	
	@Override
	public Type calcType() {
		return leftExpr.getType();
	}
	
	@Override
	public Tag calcConstant() {
		if (!(leftExpr.isConstant() && rightExpr.isConstant()))
			return null;
		
		Tag leftTag = leftExpr.getConstant();
		Tag rightTag = rightExpr.getConstant();
		
		return switch (op) {
			case ADD -> {
				if (leftExpr.getType().asPrimitive().isLikeList()) {
					AbstractListTag listTag = leftTag.copy().asAbstractListTag();
					rightTag.asAbstractListTag().asStream().forEach(tag -> listTag.add(tag.copy()));
					yield listTag;
				} else {
					CompoundTag compoundTag = leftTag.copy().asCompoundTag();
					compoundTag.merge(rightTag.copy().asCompoundTag());
					yield compoundTag;
				}
			}
			case LIST_APPEND -> {
				AbstractListTag listTag = leftTag.copy().asAbstractListTag();
				listTag.add(rightTag.copy());
				yield listTag;
			}
			case LIST_REMOVE_VALUE -> {
				AbstractListTag listTag = leftTag.copy().asAbstractListTag();
				int index = listTag.asList().indexOf(rightTag);
				if (index != -1)
					listTag.remove(index);
				yield listTag;
			}
			case REMOVE_KEY -> {
				if (leftExpr.getType().asPrimitive().isLikeList()) {
					AbstractListTag listTag = leftTag.copy().asAbstractListTag();
					long index = rightTag.asNumberTag().asLong();
					long actualIndex = (index < 0 ? listTag.size() + index : index);
					if (0 <= actualIndex && actualIndex < listTag.size())
						listTag.remove((int) actualIndex);
					yield listTag;
				} else {
					CompoundTag compoundTag = leftTag.copy().asCompoundTag();
					compoundTag.remove(rightTag.asStringTag().getValue());
					yield compoundTag;
				}
			}
		};
	}
	
}
