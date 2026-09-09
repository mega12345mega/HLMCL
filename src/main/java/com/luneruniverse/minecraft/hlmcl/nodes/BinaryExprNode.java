package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;
import java.util.stream.Stream;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.ByteTag;
import io.github.ensgijs.nbt.tag.NumberTag;
import io.github.ensgijs.nbt.tag.StringTag;
import io.github.ensgijs.nbt.tag.Tag;

public class BinaryExprNode extends ExprNode {
	
	public enum Operator {
		ADD,
		SUBTRACT,
		MULTIPLY,
		DIVIDE,
		EQUALS,
		NOT_EQUALS,
		LESS_THAN,
		LESS_THAN_OR_EQUALS,
		GREATER_THAN,
		GREATER_THAN_OR_EQUALS,
		AND,
		OR
	}
	
	private final Operator op;
	private final ExprNode leftExpr;
	private final ExprNode rightExpr;
	
	public BinaryExprNode(ParserRuleContext ctx, Operator op, ExprNode leftExpr, ExprNode rightExpr) {
		super(ctx);
		this.op = op;
		this.leftExpr = leftExpr;
		this.rightExpr = rightExpr;
	}
	
	public Operator getOp() {
		return op;
	}
	
	public ExprNode getLeftExpr() {
		return leftExpr;
	}
	
	public ExprNode getRightExpr() {
		return rightExpr;
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		if (!(leftExpr.validate(problems, function) & rightExpr.validate(problems, function)))
			return false;
		
		if (op == Operator.EQUALS || op == Operator.NOT_EQUALS)
			return true;
		
		Type leftType = leftExpr.getType(function);
		Type rightType = rightExpr.getType(function);
		
		if (leftType.isAny())
			problems.addProblem(getCtx(), "Type of left operand is unknown");
		if (rightType.isAny())
			problems.addProblem(getCtx(), "Type of right operand is unknown");
		if (leftType.isAny() || rightType.isAny())
			return false;
		
		PrimitiveType leftPrimitiveType = leftType.asPrimitive();
		PrimitiveType rightPrimitiveType = rightType.asPrimitive();
		
		if (op == Operator.ADD && (leftPrimitiveType.isLikeString() || rightPrimitiveType.isLikeString())) {
			if (leftPrimitiveType.isComplex())
				problems.addProblem(getCtx(), "Cannot concat complex type with string: " + leftPrimitiveType.getTypeString());
			if (rightPrimitiveType.isComplex())
				problems.addProblem(getCtx(), "Cannot concat complex type with string: " + rightPrimitiveType.getTypeString());
			return !(leftPrimitiveType.isComplex() || rightPrimitiveType.isComplex());
		}
		
		if (leftPrimitiveType != rightPrimitiveType) {
			problems.addProblem(getCtx(), "Mismatched types: " + leftPrimitiveType.getTypeString() + " != " + rightPrimitiveType.getTypeString());
			return false;
		}
		
		PrimitiveType inputType = leftPrimitiveType;
		
		switch (op) {
			case ADD, SUBTRACT, MULTIPLY, DIVIDE, LESS_THAN, LESS_THAN_OR_EQUALS, GREATER_THAN, GREATER_THAN_OR_EQUALS -> {
				if (!inputType.isNumber()) {
					problems.addProblem(getCtx(), "Not a number type: " + inputType.getTypeString());
					return false;
				}
				if (inputType.isBigNumber()) {
					problems.addProblem(getCtx(), "Cannot accurately calculate with number type: " + inputType.getTypeString());
					return false;
				}
			}
			case AND, OR -> {
				if (!inputType.isLikeBool()) {
					problems.addProblem(getCtx(), "Not a boolean type: " + inputType.getTypeString());
					return false;
				}
			}
			case EQUALS, NOT_EQUALS -> throw new AssertionError();
		}
		
		return true;
	}
	
	@Override
	public BinaryExprNode simplifyNonConstant(FunctionOutput function) {
		return new BinaryExprNode(getCtx(), op, leftExpr.simplify(function), rightExpr.simplify(function));
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		leftExpr.compileTo(function);
		rightExpr.compileTo(function);
		
		if (op == Operator.EQUALS || op == Operator.NOT_EQUALS) {
			function.println("execute store result storage hlmcl:data stack[-2] byte 1 run data modify storage hlmcl:data stack[-2] set from storage hlmcl:data stack[-1]");
			function.printPopStack();
			if (op == Operator.EQUALS)
				function.printNot();
			return;
		}
		
		PrimitiveType inputType = leftExpr.getType(function).asPrimitive();
		
		if (op == Operator.ADD) {
			boolean leftString = inputType.isLikeString();
			boolean rightString = rightExpr.getType(function).asPrimitive().isLikeString();
			
			if (leftString && rightString) {
				function.printInternalFunction("stack/concat");
				return;
			} else if (leftString) {
				function.printInternalFunction("stack/concat_string_number");
				return;
			} else if (rightString) {
				function.printInternalFunction("stack/concat_number_string");
				return;
			}
		}
		
		String leftProvider = "{type:storage,storage:\"hlmcl:data\",path:\"stack[-2]\"}";
		String rightProvider = "{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}";
		
		function.println("execute store result storage hlmcl:data stack[-2] " + inputType.getNumberTypeString() + " 1 run compute default " + switch (op) {
			case ADD, SUBTRACT, MULTIPLY, DIVIDE -> {
				String type = inputType.getLongComputeTypeString();
				String provider = switch (op) {
					case ADD -> "add";
					case SUBTRACT -> "sub";
					case MULTIPLY -> "mul";
					case DIVIDE -> "div";
					default -> throw new AssertionError();
				};
				String inputs;
				if (op == Operator.ADD || op == Operator.MULTIPLY)
					inputs = "inputs:[" + leftProvider + "," + rightProvider + "]";
				else
					inputs = "left:" + leftProvider + ",right:" + rightProvider;
				yield type + " {type:" + provider + "," + inputs + "}";
			}
			case EQUALS, NOT_EQUALS -> throw new AssertionError();
			case LESS_THAN, LESS_THAN_OR_EQUALS, GREATER_THAN, GREATER_THAN_OR_EQUALS -> {
				String type = inputType.getShortComputeTypeString();
				String boundType = (op == Operator.LESS_THAN || op == Operator.GREATER_THAN_OR_EQUALS ? "min" : "max");
				String result = (op == Operator.LESS_THAN_OR_EQUALS || op == Operator.GREATER_THAN_OR_EQUALS ? "on_true:1" : "on_true:0,on_false:1");
				yield "integer {type:conditional,condition:{type:" + type + "_value_check,value:" + leftProvider + ",test:{" + boundType + ":" + rightProvider + "}}," + result + "}";
			}
			case AND -> "integer {type:min,inputs:[" + leftProvider + "," + rightProvider + "]}";
			case OR -> "integer {type:max,inputs:[" + leftProvider + "," + rightProvider + "]}";
		});
		function.printPopStack();
	}
	
	@Override
	public boolean hasSideEffects() {
		return leftExpr.hasSideEffects() || rightExpr.hasSideEffects();
	}
	
	@Override
	public List<SideEffectExprNode> getSideEffects() {
		return Stream.concat(leftExpr.getSideEffects().stream(), rightExpr.getSideEffects().stream()).toList();
	}
	
	@Override
	public Type getType(FunctionOutput function) {
		return switch (op) {
			case ADD, SUBTRACT, MULTIPLY, DIVIDE -> {
				Type leftType = leftExpr.getType(function);
				Type rightType = rightExpr.getType(function);
				
				if (leftType.isAny() || rightType.isAny())
					yield AnyType.INSTANCE;
				
				PrimitiveType leftPrimitiveType = leftType.asPrimitive();
				PrimitiveType rightPrimitiveType = rightType.asPrimitive();
				
				if (op == Operator.ADD && (leftPrimitiveType.isLikeString() || rightPrimitiveType.isLikeString()))
					yield PrimitiveType.STRING;
				
				if (leftPrimitiveType != rightPrimitiveType)
					yield AnyType.INSTANCE;
				
				yield leftPrimitiveType;
			}
			case EQUALS, NOT_EQUALS, LESS_THAN, LESS_THAN_OR_EQUALS, GREATER_THAN, GREATER_THAN_OR_EQUALS, AND, OR -> PrimitiveType.BOOL;
		};
	}
	
	@Override
	public boolean isConstant(FunctionOutput function) {
		return leftExpr.isConstant(function) && rightExpr.isConstant(function);
	}
	
	@Override
	public Tag<?> calcConstant(FunctionOutput function) {
		Tag<?> leftTag = leftExpr.calcConstant(function);
		Tag<?> rightTag = rightExpr.calcConstant(function);
		
		return switch (op) {
			case ADD, SUBTRACT, MULTIPLY, DIVIDE -> {
				PrimitiveType inputType = leftExpr.getType(function).asPrimitive();
				
				if (op == Operator.ADD) {
					boolean leftString = inputType.isLikeString();
					boolean rightString = rightExpr.getType(function).asPrimitive().isLikeString();
					
					if (leftString && rightString)
						yield new StringTag(((StringTag) leftTag).getValue() + ((StringTag) rightTag).getValue());
					if (leftString)
						yield new StringTag(((StringTag) leftTag).getValue() + Util.toMacroString(rightTag));
					if (rightString)
						yield new StringTag(Util.toMacroString(leftTag) + ((StringTag) rightTag).getValue());
				}
				
				if (inputType.isLikeInt()) {
					try {
						int leftValue = ((NumberTag<?>) leftTag).asInt();
						int rightValue = ((NumberTag<?>) rightTag).asInt();
						
						yield inputType.newIntTag(switch (op) {
							case ADD -> Math.addExact(leftValue, rightValue);
							case SUBTRACT -> Math.subtractExact(leftValue, rightValue);
							case MULTIPLY -> Math.multiplyExact(leftValue, rightValue);
							case DIVIDE -> leftValue / rightValue;
							default -> throw new AssertionError();
						});
					} catch (ArithmeticException e) {
						yield inputType.newDefaultTag();
					}
				} else if (inputType.isLikeFloat()) {
					float leftValue = ((NumberTag<?>) leftTag).asFloat();
					float rightValue = ((NumberTag<?>) rightTag).asFloat();
					
					float output = switch (op) {
						case ADD -> leftValue + rightValue;
						case SUBTRACT -> leftValue - rightValue;
						case MULTIPLY -> leftValue * rightValue;
						case DIVIDE -> leftValue / rightValue;
						default -> throw new AssertionError();
					};
					
					if (Float.isFinite(output))
						yield inputType.newFloatTag(output);
					yield inputType.newDefaultTag();
				} else {
					throw new AssertionError();
				}
			}
			case EQUALS -> new ByteTag(leftTag.equals(rightTag));
			case NOT_EQUALS -> new ByteTag(!leftTag.equals(rightTag));
			case LESS_THAN, LESS_THAN_OR_EQUALS, GREATER_THAN, GREATER_THAN_OR_EQUALS -> {
				@SuppressWarnings("unchecked")
				int comparison = ((Comparable<NumberTag<?>>) leftTag).compareTo((NumberTag<?>) rightTag);
				yield new ByteTag(switch (op) {
					case LESS_THAN -> comparison < 0;
					case LESS_THAN_OR_EQUALS -> comparison <= 0;
					case GREATER_THAN -> comparison > 0;
					case GREATER_THAN_OR_EQUALS -> comparison >= 0;
					default -> throw new AssertionError();
				});
			}
			case AND -> new ByteTag(((ByteTag) leftTag).asBoolean() && ((ByteTag) rightTag).asBoolean());
			case OR -> new ByteTag(((ByteTag) leftTag).asBoolean() || ((ByteTag) rightTag).asBoolean());
		};
	}
	
	@Override
	public String toString() {
		return "(binary_expr " + leftExpr + " " + op + " " + rightExpr + ")";
	}
	
}
