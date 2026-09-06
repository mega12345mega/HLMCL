package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.MCFFile;
import com.luneruniverse.minecraft.hlmcl.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.ProblemList;

public class UnaryExprNode extends ExprNode {
	
	public enum Operator {
		NEGATE,
		NOT
	}
	
	private final Operator op;
	private final ExprNode expr;
	
	public UnaryExprNode(ParserRuleContext context, Operator op, ExprNode expr) {
		super(context);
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
	public void validate(ProblemList problems) {
		PrimitiveType type = expr.getType();
		
		switch (op) {
			case NEGATE -> {
				// TODO support all number types
				if (type != PrimitiveType.INT && type != PrimitiveType.FLOAT)
					problems.addProblem(getContext(), "Not the type 'int' or 'float': " + type.getTypeString());
			}
			case NOT -> {
				if (!type.isLikeBool())
					problems.addProblem(getContext(), "Not a boolean type: " + type.getTypeString());
			}
		}
	}
	
	@Override
	public PrimitiveType getType() {
		return expr.getType();
	}
	
	@Override
	public void compileTo(MCFFile file) {
		expr.compileTo(file);
		
		file.println("data modify storage hlmcl:data stack[-1] set compute default " + switch (op) {
			case NEGATE -> switch (expr.getType()) {
				case INT -> "integer";
				case FLOAT -> "float";
				default -> throw new AssertionError();
			} + " {type:sub,left:0,right:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}}";
			case NOT -> "integer {type:sub,left:1,right:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}}";
		});
	}
	
	@Override
	public String toString() {
		return "(unary_expr " + op + " " + expr + ")";
	}
	
}
