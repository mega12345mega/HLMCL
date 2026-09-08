package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import net.querz.nbt.tag.NumberTag;
import net.querz.nbt.tag.StringTag;
import net.querz.nbt.tag.Tag;

public class ToTypeExprNode extends ExprNode {
	
	private final PrimitiveType type;
	private final ExprNode expr;
	
	public ToTypeExprNode(ParserRuleContext ctx, PrimitiveType type, ExprNode expr) {
		super(ctx);
		this.type = type;
		this.expr = expr;
	}
	
	@Override
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		expr.validate(problems, datapack, function);
		
		Type exprType = expr.getType(datapack, function);
		
		if (exprType.isAny()) {
			problems.addProblem(getCtx(), "Type of argument is unknown");
			return;
		}
		
		PrimitiveType inputType = exprType.asPrimitive();
		
		if (type == inputType)
			return;
		
		if (type.isNumber() && inputType.isNumber()) {
			if (type == PrimitiveType.DOUBLE && inputType == PrimitiveType.FLOAT)
				problems.addProblem(getCtx(), "Cannot accurately convert 'float' to 'double'");
			else if (type == PrimitiveType.LONG && inputType.isLikeFloat())
				problems.addProblem(getCtx(), "Cannot accurately convert '" + inputType.getTypeString() + "' to 'long'");
			return;
		}
		
		if (type == PrimitiveType.STRING && !inputType.isComplex())
			return;
		
		problems.addProblem(getCtx(), "Cannot convert type to '" + type.getTypeString() + "': " + inputType.getTypeString());
	}
	
	@Override
	public ToTypeExprNode simplifyNonConstant(DatapackOutput datapack, FunctionOutput function) {
		return new ToTypeExprNode(getCtx(), type, expr.simplify(datapack, function));
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		expr.compileTo(problems, datapack, function);
		
		PrimitiveType inputType = expr.getType(datapack, function).asPrimitive();
		
		if (type == inputType)
			return;
		
		if (type.isNumber() && inputType.isNumber()) {
			if (type == PrimitiveType.FLOAT && inputType == PrimitiveType.DOUBLE)
				function.println("data modify storage hlmcl:data stack[-1] set compute default float {type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}");
			else
				function.println("execute store result storage hlmcl:data stack[-1] " + type.getNumberTypeString() + " 1 run data get storage hlmcl:data stack[-1]");
			return;
		}
		
		if (type == PrimitiveType.STRING && !inputType.isComplex()) {
			function.println("data modify storage hlmcl:data stack[-1] set string storage hlmcl:data stack[-1]");
			return;
		}
		
		throw new AssertionError();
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
		return type;
	}
	
	@Override
	public boolean isConstant(DatapackOutput datapack, FunctionOutput function) {
		return expr.isConstant(datapack, function);
	}
	
	@Override
	public Tag<?> calcConstant(DatapackOutput datapack, FunctionOutput function) {
		PrimitiveType inputType = expr.getType(datapack, function).asPrimitive();
		Tag<?> inputTag = expr.calcConstant(datapack, function);
		
		if (type == inputType)
			return inputTag;
		
		if (type.isNumber() && inputType.isNumber()) {
			if (type.isLikeInt())
				return type.newIntTag(((NumberTag<?>) inputTag).asInt());
			else if (type.isLikeFloat())
				return type.newFloatTag(((NumberTag<?>) inputTag).asFloat());
			else
				throw new AssertionError();
		}
		
		if (type == PrimitiveType.STRING && !inputType.isComplex())
			return new StringTag(Util.toSNBT(inputTag));
		
		throw new AssertionError();
	}
	
	@Override
	public String toString() {
		return "(to_type_expr " + type + " " + expr + ")";
	}
	
}
