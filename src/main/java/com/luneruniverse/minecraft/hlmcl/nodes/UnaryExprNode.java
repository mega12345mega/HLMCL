package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.ProblemList;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;

import net.querz.nbt.tag.ByteTag;
import net.querz.nbt.tag.FloatTag;
import net.querz.nbt.tag.IntTag;
import net.querz.nbt.tag.Tag;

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
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		PrimitiveType type = expr.getType(datapack, function);
		
		switch (op) {
			case NEGATE -> {
				// TODO support all number types
				if (type != PrimitiveType.INT && type != PrimitiveType.FLOAT)
					problems.addProblem(getCtx(), "Not the type 'int' or 'float': " + type.getTypeString());
			}
			case NOT -> {
				if (!type.isLikeBool())
					problems.addProblem(getCtx(), "Not a boolean type: " + type.getTypeString());
			}
		}
	}
	
	@Override
	public UnaryExprNode simplifyNonConstant(DatapackOutput datapack, FunctionOutput function) {
		return new UnaryExprNode(getCtx(), op, expr.simplify(datapack, function));
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		expr.compileTo(problems, datapack, function);
		
		PrimitiveType type = expr.getType(datapack, function);
		
		function.println("execute store result storage hlmcl:data stack[-1] " + type.getNumberTypeString() + " 1 run compute default " + switch (op) {
			case NEGATE -> switch (type) {
				case INT -> "integer";
				case FLOAT -> "float";
				default -> throw new AssertionError();
			} + " {type:sub,left:0,right:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}}";
			case NOT -> "integer {type:sub,left:1,right:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}}";
		});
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
	public PrimitiveType getType(DatapackOutput datapack, FunctionOutput function) {
		return expr.getType(datapack, function);
	}
	
	@Override
	public boolean isConstant(DatapackOutput datapack, FunctionOutput function) {
		return expr.isConstant(datapack, function);
	}
	
	@Override
	public Tag<?> calcConstant(DatapackOutput datapack, FunctionOutput function) {
		Tag<?> valueTag = expr.calcConstant(datapack, function);
		
		return switch (op) {
			case NEGATE -> switch (expr.getType(datapack, function)) {
				case INT -> {
					int value = ((IntTag) valueTag).asInt();
					yield new IntTag(value == Integer.MIN_VALUE ? 0 : 0 - value);
				}
				case FLOAT -> {
					float value = ((FloatTag) valueTag).asFloat();
					float output = 0 - value;
					yield new FloatTag(Float.isFinite(output) ? output : 0);
				}
				default -> throw new AssertionError();
			};
			case NOT -> new ByteTag(!((ByteTag) valueTag).asBoolean());
		};
	}
	
	@Override
	public String toString() {
		return "(unary_expr " + op + " " + expr + ")";
	}
	
}
