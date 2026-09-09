package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.ByteTag;
import io.github.ensgijs.nbt.tag.NumberTag;
import io.github.ensgijs.nbt.tag.Tag;

public class UnaryExprNode extends ExprNode {
	
	public enum Operator {
		NEGATE,
		NOT
	}
	
	private final Operator op;
	private final ExprNode expr;
	
	public UnaryExprNode(ParserRuleContext ctx, Operator op, ExprNode expr) {
		super(ctx);
		this.op = op;
		this.expr = expr;
	}
	
	public Operator getOp() {
		return op;
	}
	
	public ExprNode getExpr() {
		return expr;
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		if (!expr.validate(problems, function))
			return false;
		
		Type exprType = expr.getType(function);
		
		if (exprType.isAny()) {
			problems.addProblem(getCtx(), "Type of operand is unknown");
			return false;
		}
		
		PrimitiveType type = exprType.asPrimitive();
		
		switch (op) {
			case NEGATE -> {
				if (!type.isNumber()) {
					problems.addProblem(getCtx(), "Not a number type: " + type.getTypeString());
					return false;
				}
				if (type.isBigNumber()) {
					problems.addProblem(getCtx(), "Cannot accurately calculate with number type: " + type.getTypeString());
					return false;
				}
			}
			case NOT -> {
				if (!type.isLikeBool()) {
					problems.addProblem(getCtx(), "Not a boolean type: " + type.getTypeString());
					return false;
				}
			}
		}
		
		return true;
	}
	
	@Override
	public UnaryExprNode simplifyNonConstant(FunctionOutput function) {
		return new UnaryExprNode(getCtx(), op, expr.simplify(function));
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		expr.compileTo(function);
		
		switch (op) {
			case NEGATE -> {
				PrimitiveType type = expr.getType(function).asPrimitive();
				function.println(
						"execute store result storage hlmcl:data stack[-1] " + type.getNumberTypeString() +
						" 1 run compute default " + type.getLongComputeTypeString() +
						" {type:sub,left:0,right:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}}");
			}
			case NOT -> function.printNot();
		}
	}
	
	@Override
	public boolean hasSideEffects() {
		return expr.hasSideEffects();
	}
	
	@Override
	public List<? extends SideEffectExprNode> getSideEffects() {
		return expr.getSideEffects();
	}
	
	@Override
	public Type getType(FunctionOutput function) {
		return expr.getType(function);
	}
	
	@Override
	public boolean isConstant(FunctionOutput function) {
		return expr.isConstant(function);
	}
	
	@Override
	public Tag<?> calcConstant(FunctionOutput function) {
		Tag<?> valueTag = expr.calcConstant(function);
		
		return switch (op) {
			case NEGATE -> {
				PrimitiveType type = expr.getType(function).asPrimitive();
				if (type.isLikeInt()) {
					int value = ((NumberTag<?>) valueTag).asInt();
					yield type.newIntTag(value == Integer.MIN_VALUE ? 0 : 0 - value);
				} else if (type.isLikeFloat()) {
					float value = ((NumberTag<?>) valueTag).asFloat();
					float output = 0 - value;
					yield type.newFloatTag(Float.isFinite(output) ? output : 0);
				} else {
					throw new AssertionError();
				}
			}
			case NOT -> new ByteTag(!((ByteTag) valueTag).asBoolean());
		};
	}
	
	@Override
	public String toString() {
		return "(unary_expr " + op + " " + expr + ")";
	}
	
}
