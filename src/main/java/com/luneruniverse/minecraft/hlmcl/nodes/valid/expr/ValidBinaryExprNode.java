package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.List;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nbt.ByteTag;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.BinaryOperator;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidBinaryExprNode extends ValidExprNode<Tag> {
	
	private final BinaryOperator op;
	private final ValidExprNode<?> leftExpr;
	private final ValidExprNode<?> rightExpr;
	
	public ValidBinaryExprNode(SyntaxNode<?> syntax, FunctionState state, BinaryOperator op, ValidExprNode<?> leftExpr, ValidExprNode<?> rightExpr) {
		super(syntax, state);
		this.op = op;
		this.leftExpr = leftExpr;
		this.rightExpr = rightExpr;
	}
	
	@Override
	public String getName() {
		return "binary_expr:" + op;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, leftExpr.toTree(), rightExpr.toTree());
	}
	
	@Override
	protected ValidBinaryExprNode simplifyNonConstant() {
		return new ValidBinaryExprNode(getSyntax(), getState(), op, leftExpr.simplify(), rightExpr.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		leftExpr.compileTo(function);
		rightExpr.compileTo(function);
		
		if (op == BinaryOperator.EQUALS || op == BinaryOperator.NOT_EQUALS) {
			function.println("execute store result storage hlmcl:data stack[-2] byte 1 run data modify storage hlmcl:data stack[-2] set from storage hlmcl:data stack[-1]");
			function.printPopStack();
			if (op == BinaryOperator.EQUALS)
				function.printNot();
			return;
		}
		
		if (op == BinaryOperator.ADD) {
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
		}
		
		PrimitiveType inputType = leftExpr.getType().asPrimitive();
		PrimitiveType outputType = getType().asPrimitive();
		
		String setter;
		if (outputType == PrimitiveType.FLOAT)
			setter = "data modify storage hlmcl:data stack[-2] set compute default float ";
		else
			setter = "execute store result storage hlmcl:data stack[-2] " + outputType.getNumberTypeString() + " 1 run compute default integer ";
		
		String leftProvider = "{type:storage,storage:\"hlmcl:data\",path:\"stack[-2]\"}";
		String rightProvider = "{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}";
		
		function.println(setter + switch (op) {
			case ADD, SUBTRACT, MULTIPLY, DIVIDE -> {
				String provider = switch (op) {
					case ADD -> "add";
					case SUBTRACT -> "sub";
					case MULTIPLY -> "mul";
					case DIVIDE -> "div";
					default -> throw new AssertionError();
				};
				String inputs;
				if (op == BinaryOperator.ADD || op == BinaryOperator.MULTIPLY)
					inputs = "inputs:[" + leftProvider + "," + rightProvider + "]";
				else
					inputs = "left:" + leftProvider + ",right:" + rightProvider;
				yield "{type:" + provider + "," + inputs + "}";
			}
			case EQUALS, NOT_EQUALS -> throw new AssertionError();
			case LESS_THAN, LESS_THAN_OR_EQUALS, GREATER_THAN, GREATER_THAN_OR_EQUALS -> {
				String type = inputType.getShortComputeTypeString();
				String boundType = (op == BinaryOperator.LESS_THAN || op == BinaryOperator.GREATER_THAN_OR_EQUALS ? "min" : "max");
				String result = (op == BinaryOperator.LESS_THAN_OR_EQUALS || op == BinaryOperator.GREATER_THAN_OR_EQUALS ? "on_true:1" : "on_true:0,on_false:1");
				yield "{type:conditional,condition:{type:" + type + "_value_check,value:" + leftProvider + ",test:{" + boundType + ":" + rightProvider + "}}," + result + "}";
			}
			case AND -> "{type:min,inputs:[" + leftProvider + "," + rightProvider + "]}";
			case OR -> "{type:max,inputs:[" + leftProvider + "," + rightProvider + "]}";
		});
		function.printPopStack();
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return Stream.concat(leftExpr.getSideEffects().stream(), rightExpr.getSideEffects().stream()).toList();
	}
	
	@Override
	public Type calcType() {
		return switch (op) {
			case ADD, SUBTRACT, MULTIPLY, DIVIDE -> {
				if (op == BinaryOperator.ADD && (
						!leftExpr.getType().isAny() && leftExpr.getType().asPrimitive() == PrimitiveType.STRING
						|| !rightExpr.getType().isAny() && rightExpr.getType().asPrimitive().isLikeString())) {
					yield PrimitiveType.STRING;
				}
				
				yield leftExpr.getType();
			}
			case EQUALS, NOT_EQUALS, LESS_THAN, LESS_THAN_OR_EQUALS, GREATER_THAN, GREATER_THAN_OR_EQUALS, AND, OR -> PrimitiveType.BOOL;
		};
	}
	
	@Override
	public Tag calcConstant() {
		if (!(leftExpr.isConstant() && rightExpr.isConstant()))
			return null;
		
		Tag leftTag = leftExpr.getConstant();
		Tag rightTag = rightExpr.getConstant();
		
		return switch (op) {
			case ADD, SUBTRACT, MULTIPLY, DIVIDE -> {
				if (op == BinaryOperator.ADD) {
					boolean leftString = !leftExpr.getType().isAny() && leftExpr.getType().asPrimitive().isLikeString();
					boolean rightString = !rightExpr.getType().isAny() && rightExpr.getType().asPrimitive().isLikeString();
					
					if (leftString && rightString)
						yield new StringTag(leftTag.asStringTag().getValue() + rightTag.asStringTag().getValue());
					if (leftString)
						yield new StringTag(leftTag.asStringTag().getValue() + Util.castToString(rightExpr.getType(), rightTag));
					if (rightString)
						yield new StringTag(Util.castToString(leftExpr.getType(), leftTag) + rightTag.asStringTag().getValue());
				}
				
				PrimitiveType inputType = leftExpr.getType().asPrimitive();
				
				if (inputType.isLikeInt()) {
					try {
						int leftValue = leftTag.asNumberTag().asInt();
						int rightValue = rightTag.asNumberTag().asInt();
						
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
					float leftValue = leftTag.asNumberTag().asFloat();
					float rightValue = rightTag.asNumberTag().asFloat();
					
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
				int comparison = leftTag.asNumberTag().compareTo(rightTag.asNumberTag());
				yield new ByteTag(switch (op) {
					case LESS_THAN -> comparison < 0;
					case LESS_THAN_OR_EQUALS -> comparison <= 0;
					case GREATER_THAN -> comparison > 0;
					case GREATER_THAN_OR_EQUALS -> comparison >= 0;
					default -> throw new AssertionError();
				});
			}
			case AND -> new ByteTag(leftTag.asByteTag().asBoolean() && rightTag.asByteTag().asBoolean());
			case OR -> new ByteTag(leftTag.asByteTag().asBoolean() || rightTag.asByteTag().asBoolean());
		};
	}
	
}
