package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.BinaryOperator;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidBinaryExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxBinaryExprNode extends SyntaxExprNode<ValidBinaryExprNode> {
	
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
	public ValidBinaryExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> leftExpr = this.leftExpr.validate(problems, state);
		ValidExprNode<?> rightExpr = this.rightExpr.validate(problems, state);
		
		if (leftExpr == null || rightExpr == null)
			return null;
		
		if (op == BinaryOperator.EQUALS || op == BinaryOperator.NOT_EQUALS)
			return new ValidBinaryExprNode(this, state.get(), op, leftExpr, rightExpr);
		
		Type leftType = leftExpr.getType();
		Type rightType = rightExpr.getType();
		
		if (leftType.isAny())
			problems.addProblem(getCtx(), "Type of left operand is unknown");
		if (rightType.isAny())
			problems.addProblem(getCtx(), "Type of right operand is unknown");
		if (leftType.isAny() || rightType.isAny())
			return null;
		
		PrimitiveType leftPrimitiveType = leftType.asPrimitive();
		PrimitiveType rightPrimitiveType = rightType.asPrimitive();
		
		if (op == BinaryOperator.ADD && (leftPrimitiveType.isLikeString() || rightPrimitiveType.isLikeString())) {
			if (leftPrimitiveType.isComplex())
				problems.addProblem(getCtx(), "Cannot concat complex type with string: " + leftPrimitiveType.getTypeString());
			if (rightPrimitiveType.isComplex())
				problems.addProblem(getCtx(), "Cannot concat complex type with string: " + rightPrimitiveType.getTypeString());
			if (leftPrimitiveType.isComplex() || rightPrimitiveType.isComplex())
				return null;
			return new ValidBinaryExprNode(this, state.get(), op, leftExpr, rightExpr);
		}
		
		if (leftPrimitiveType != rightPrimitiveType) {
			problems.addProblem(getCtx(), "Mismatched types: " + leftPrimitiveType.getTypeString() + " != " + rightPrimitiveType.getTypeString());
			return null;
		}
		
		PrimitiveType inputType = leftPrimitiveType;
		
		switch (op) {
			case ADD, SUBTRACT, MULTIPLY, DIVIDE, LESS_THAN, LESS_THAN_OR_EQUALS, GREATER_THAN, GREATER_THAN_OR_EQUALS -> {
				if (!inputType.isNumber()) {
					problems.addProblem(getCtx(), "Not a number type: " + inputType.getTypeString());
					return null;
				}
				if (inputType.isBigNumber()) {
					problems.addProblem(getCtx(), "Cannot accurately calculate with number type: " + inputType.getTypeString());
					return null;
				}
			}
			case AND, OR -> {
				if (!inputType.isLikeBool()) {
					problems.addProblem(getCtx(), "Not a boolean type: " + inputType.getTypeString());
					return null;
				}
			}
			case EQUALS, NOT_EQUALS -> throw new AssertionError();
		}
		
		return new ValidBinaryExprNode(this, state.get(), op, leftExpr, rightExpr);
	}
	
}
