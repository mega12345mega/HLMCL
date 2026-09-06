package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.MCFFile;
import com.luneruniverse.minecraft.hlmcl.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.ProblemList;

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
	
	public BinaryExprNode(ParserRuleContext context, Operator op, ExprNode leftExpr, ExprNode rightExpr) {
		super(context);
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
	public void validate(ProblemList problems) {
		leftExpr.validate(problems);
		rightExpr.validate(problems);
		
		PrimitiveType leftType = leftExpr.getType();
		PrimitiveType rightType = rightExpr.getType();
		
		if (leftType != rightType) {
			problems.addProblem(getContext(), "Mismatched types: " + leftType.getTypeString() + " != " + rightType.getTypeString());
			return;
		}
		
		switch (op) {
			case ADD, SUBTRACT, MULTIPLY, DIVIDE -> {
				// TODO support all number types
				if (leftType != PrimitiveType.INT && leftType != PrimitiveType.FLOAT)
					problems.addProblem(getContext(), "Not the type 'int' or 'float': " + leftType.getTypeString());
			}
			case EQUALS, NOT_EQUALS -> {
				// TODO support all types
				if (leftType.isLikeString() || leftType.isComplex())
					problems.addProblem(getContext(), "Type doesn't support equality testing: " + leftType.getTypeString());
			}
			case LESS_THAN, LESS_THAN_OR_EQUALS, GREATER_THAN, GREATER_THAN_OR_EQUALS -> {
				if (!leftType.isNumber())
					problems.addProblem(getContext(), "Not a number type: " + leftType.getTypeString());
			}
			case AND, OR -> {
				if (!leftType.isLikeBool())
					problems.addProblem(getContext(), "Not a boolean type: " + leftType.getTypeString());
			}
		}
	}
	
	@Override
	public PrimitiveType getType() {
		return switch (op) {
			case ADD, SUBTRACT, MULTIPLY, DIVIDE -> leftExpr.getType();
			case EQUALS, NOT_EQUALS, LESS_THAN, LESS_THAN_OR_EQUALS, GREATER_THAN, GREATER_THAN_OR_EQUALS, AND, OR -> PrimitiveType.BOOL;
		};
	}
	
	@Override
	public void compileTo(MCFFile file) {
		leftExpr.compileTo(file);
		rightExpr.compileTo(file);
		
		String leftProvider = "{type:storage,storage:\"hlmcl:data\",path:\"stack[-2]\"}";
		String rightProvider = "{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}";
		
		file.println("data modify storage hlmcl:data stack[-2] set compute default " + switch (op) {
			case ADD, SUBTRACT, MULTIPLY, DIVIDE -> {
				String type = (leftExpr.getType() == PrimitiveType.INT ? "integer" : "float");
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
			case EQUALS, NOT_EQUALS -> {
				String type = (leftExpr.getType().isLikeFloat() ? "float" : "int");
				String result = (op == Operator.EQUALS ? "on_true:1" : "on_true:0,on_false:1");
				yield "integer {type:conditional,condition:{type:" + type + "_value_check,value:" + leftProvider + ",test:" + rightProvider + "}," + result + "}";
			}
			case LESS_THAN, LESS_THAN_OR_EQUALS, GREATER_THAN, GREATER_THAN_OR_EQUALS -> {
				String type = (leftExpr.getType().isLikeFloat() ? "float" : "int");
				String boundType = (op == Operator.LESS_THAN || op == Operator.GREATER_THAN_OR_EQUALS ? "min" : "max");
				String result = (op == Operator.LESS_THAN_OR_EQUALS || op == Operator.GREATER_THAN_OR_EQUALS ? "on_true:1" : "on_true:0,on_false:1");
				yield "integer {type:conditional,condition:{type:" + type + "_value_check,value:" + leftProvider + ",test:{" + boundType + ":" + rightProvider + "}}," + result + "}";
			}
			case AND -> "integer {type:min,inputs:[" + leftProvider + "," + rightProvider + "]}";
			case OR -> "integer {type:max,inputs:[" + leftProvider + "," + rightProvider + "]}";
		});
		file.println("data remove storage hlmcl:data stack[-1]");
	}
	
	@Override
	public String toString() {
		return "(binary_expr " + leftExpr + " " + op + " " + rightExpr + ")";
	}
	
}
