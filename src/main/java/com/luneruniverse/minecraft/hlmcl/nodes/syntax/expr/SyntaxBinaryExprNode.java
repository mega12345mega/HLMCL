package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.BinaryCollectionOperator;
import com.luneruniverse.minecraft.hlmcl.nodes.BinaryMathOperator;
import com.luneruniverse.minecraft.hlmcl.nodes.BinaryOperator;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidBinaryCollectionExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidBinaryMathExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidStringConcatExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxBinaryExprNode extends SyntaxExprNode<ValidExprNode<?>> {
	
	private final BinaryOperator op;
	private final SyntaxExprNode<?> leftExpr;
	private final SyntaxExprNode<?> rightExpr;
	
	public SyntaxBinaryExprNode(ParserRuleContext ctx, BinaryOperator op, SyntaxExprNode<?> leftExpr, SyntaxExprNode<?> rightExpr) {
		super(ctx);
		this.op = op;
		this.leftExpr = leftExpr;
		this.rightExpr = rightExpr;
	}
	
	@Override
	public String getName() {
		return "binary_expr:" + op;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, leftExpr.toTree(), rightExpr.toTree());
	}
	
	@Override
	public ValidExprNode<?> validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> leftExpr = this.leftExpr.validate(problems, state);
		ValidExprNode<?> rightExpr = this.rightExpr.validate(problems, state);
		
		if (leftExpr == null || rightExpr == null)
			return null;
		
		Type leftType = leftExpr.getType();
		Type rightType = rightExpr.getType();
		
		if (op instanceof BinaryCollectionOperator collectionOp) {
			switch (collectionOp) {
				case ADD -> throw new AssertionError();
				case LIST_APPEND, LIST_REMOVE_VALUE -> {
					if (leftType.isAny() || !leftType.asPrimitive().isLikeList()) {
						problems.addError(this.leftExpr.getCtx(), "Not a list-like type: " + leftType.getTypeString());
						return null;
					}
					
					switch (leftType.asPrimitive()) {
						case LIST -> {}
						case BLIST -> {
							if (rightType.isAny() || rightType.asPrimitive() != PrimitiveType.BYTE) {
								problems.addError(this.rightExpr.getCtx(), "Not a byte: " + rightType.getTypeString());
								return null;
							}
						}
						case ILIST -> {
							if (rightType.isAny() || rightType.asPrimitive() != PrimitiveType.INT) {
								problems.addError(this.rightExpr.getCtx(), "Not an int: " + rightType.getTypeString());
								return null;
							}
						}
						case LLIST -> {
							if (rightType.isAny() || rightType.asPrimitive() != PrimitiveType.LONG) {
								problems.addError(this.rightExpr.getCtx(), "Not a long: " + rightType.getTypeString());
								return null;
							}
						}
						default -> throw new AssertionError();
					}
				}
				case REMOVE_KEY -> {
					if (leftType.isAny() || !leftType.asPrimitive().isCollection()) {
						problems.addError(this.leftExpr.getCtx(), "Not a collection type: " + leftType.getTypeString());
						return null;
					}
					
					if (leftType.asPrimitive().isLikeList()) {
						if (rightType.isAny() || !rightType.asPrimitive().isLikeInt()) {
							problems.addError(this.rightExpr.getCtx(), "Not an int-like type: " + rightType.getTypeString());
							return null;
						}
					} else {
						if (rightType.isAny() || rightType.asPrimitive() != PrimitiveType.STRING) {
							problems.addError(this.rightExpr.getCtx(), "Not a string: " + rightType.getTypeString());
							return null;
						}
					}
				}
			}
			
			return new ValidBinaryCollectionExprNode(this, state.get(), collectionOp, leftExpr, rightExpr);
		}
		
		if (op == BinaryMathOperator.EQUALS || op == BinaryMathOperator.NOT_EQUALS)
			return new ValidBinaryMathExprNode(this, state.get(), (BinaryMathOperator) op, leftExpr, rightExpr);
		
		if (op == BinaryMathOperator.ADD && (
				!leftType.isAny() && leftType.asPrimitive() == PrimitiveType.STRING
				|| !rightType.isAny() && rightType.asPrimitive().isLikeString())) {
			return new ValidStringConcatExprNode(this, state.get(), leftExpr, rightExpr);
		}
		
		if (leftType.isAny())
			problems.addError(getCtx(), "Type of left operand is unknown");
		if (rightType.isAny())
			problems.addError(getCtx(), "Type of right operand is unknown");
		if (leftType.isAny() || rightType.isAny())
			return null;
		
		PrimitiveType leftPrimitiveType = leftType.asPrimitive();
		PrimitiveType rightPrimitiveType = rightType.asPrimitive();
		
		if (leftPrimitiveType != rightPrimitiveType) {
			problems.addError(getCtx(), "Mismatched types: " + leftPrimitiveType.getTypeString() + " != " + rightPrimitiveType.getTypeString());
			return null;
		}
		
		PrimitiveType inputType = leftPrimitiveType;
		
		if (op == BinaryMathOperator.ADD && inputType.isCollection())
			return new ValidBinaryCollectionExprNode(this, state.get(), BinaryCollectionOperator.ADD, leftExpr, rightExpr);
		
		switch ((BinaryMathOperator) op) {
			case ADD, SUBTRACT, MULTIPLY, DIVIDE, LESS_THAN, LESS_THAN_OR_EQUALS, GREATER_THAN, GREATER_THAN_OR_EQUALS -> {
				if (!inputType.isNumber()) {
					problems.addError(getCtx(), "Not a number type: " + inputType.getTypeString());
					return null;
				}
				if (inputType.isBigNumber()) {
					problems.addError(getCtx(), "Cannot accurately calculate with number type: " + inputType.getTypeString());
					return null;
				}
			}
			case AND, OR -> {
				if (!inputType.isLikeBool()) {
					problems.addError(getCtx(), "Not a boolean type: " + inputType.getTypeString());
					return null;
				}
			}
			case EQUALS, NOT_EQUALS -> throw new AssertionError();
		}
		
		return new ValidBinaryMathExprNode(this, state.get(), (BinaryMathOperator) op, leftExpr, rightExpr);
	}
	
}
