package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.UnaryOperator;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidUnaryExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxUnaryExprNode extends SyntaxExprNode<ValidUnaryExprNode> {
	
	private final UnaryOperator op;
	private final SyntaxExprNode<?> expr;
	
	public SyntaxUnaryExprNode(ParserRuleContext ctx, UnaryOperator op, SyntaxExprNode<?> expr) {
		super(ctx);
		this.op = op;
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "unary_expr:" + op;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	public ValidUnaryExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> expr = this.expr.validate(problems, state);
		if (expr == null)
			return null;
		
		Type exprType = expr.getType();
		
		if (exprType.isAny()) {
			problems.addError(getCtx(), "Type of operand is unknown");
			return null;
		}
		
		PrimitiveType type = exprType.asPrimitive();
		
		switch (op) {
			case NEGATE -> {
				if (!type.isNumber()) {
					problems.addError(getCtx(), "Not a number type: " + type.getTypeString());
					return null;
				}
				if (type.isBigNumber()) {
					problems.addError(getCtx(), "Cannot accurately calculate with number type: " + type.getTypeString());
					return null;
				}
			}
			case NOT -> {
				if (!type.isLikeBool()) {
					problems.addError(getCtx(), "Not a boolean type: " + type.getTypeString());
					return null;
				}
			}
		}
		
		return new ValidUnaryExprNode(this, state.get(), op, expr);
	}
	
}
