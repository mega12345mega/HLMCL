package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.LongTag;
import io.github.ensgijs.nbt.tag.NumberTag;
import io.github.ensgijs.nbt.tag.StringTag;
import io.github.ensgijs.nbt.tag.Tag;

public class ToTypeExprNode extends ExprNode {
	
	private final PrimitiveType type;
	private final ExprNode expr;
	
	public ToTypeExprNode(ParserRuleContext ctx, PrimitiveType type, ExprNode expr) {
		super(ctx);
		this.type = type;
		this.expr = expr;
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		if (!expr.validate(problems, function))
			return false;
		
		Type exprType = expr.getType(function);
		
		if (exprType.isAny()) {
			problems.addProblem(getCtx(), "Type of argument is unknown");
			return false;
		}
		
		PrimitiveType inputType = exprType.asPrimitive();
		
		if (type == inputType)
			return true;
		
		if (type.isNumber() && inputType.isNumber())
			return true;
		
		if (type == PrimitiveType.STRING && !inputType.isComplex())
			return true;
		
		problems.addProblem(getCtx(), "Cannot convert type to '" + type.getTypeString() + "': " + inputType.getTypeString());
		return false;
	}
	
	@Override
	public ToTypeExprNode simplifyNonConstant(FunctionOutput function) {
		return new ToTypeExprNode(getCtx(), type, expr.simplify(function));
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		expr.compileTo(function);
		
		PrimitiveType inputType = expr.getType(function).asPrimitive();
		
		if (type == inputType)
			return;
		
		if (type.isNumber() && inputType.isNumber()) {
			if (type == PrimitiveType.FLOAT && inputType == PrimitiveType.DOUBLE) {
				function.println("data modify storage hlmcl:data stack[-1] set compute default float {type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}");
			} else if (type == PrimitiveType.DOUBLE && inputType == PrimitiveType.FLOAT) {
				function.println("data modify entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] fall_distance set from storage hlmcl:data stack[-1]");
				function.println("data modify storage hlmcl:data stack[-1] set from entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] fall_distance");
			} else if (type == PrimitiveType.LONG && inputType.isLikeFloat()) {
				function.println("data modify storage hlmcl:data long_array[0] set from storage hlmcl:data stack[-1]");
				function.println("data modify storage hlmcl:data stack[-1] set from storage hlmcl:data long_array[0]");
			} else {
				function.println("execute store result storage hlmcl:data stack[-1] " + type.getNumberTypeString() + " 1 run data get storage hlmcl:data stack[-1]");
			}
			return;
		}
		
		if (type == PrimitiveType.STRING && !inputType.isComplex()) {
			function.printInternalFunction("stack/to_string");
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
	public PrimitiveType getType(FunctionOutput function) {
		return type;
	}
	
	@Override
	public boolean isConstant(FunctionOutput function) {
		return expr.isConstant(function);
	}
	
	@Override
	public Tag<?> calcConstant(FunctionOutput function) {
		PrimitiveType inputType = expr.getType(function).asPrimitive();
		Tag<?> inputTag = expr.calcConstant(function);
		
		if (type == inputType)
			return inputTag;
		
		if (type.isNumber() && inputType.isNumber()) {
			if (type == PrimitiveType.LONG)
				return new LongTag(((NumberTag<?>) inputTag).asLong());
			else if (type.isLikeInt())
				return type.newIntTag(((NumberTag<?>) inputTag).asInt());
			else if (type.isLikeFloat())
				return type.newFloatTag(((NumberTag<?>) inputTag).asFloat());
			else
				throw new AssertionError();
		}
		
		if (type == PrimitiveType.STRING && !inputType.isComplex())
			return new StringTag(Util.toMacroString(inputTag));
		
		throw new AssertionError();
	}
	
	@Override
	public String toString() {
		return "(to_type_expr " + type + " " + expr + ")";
	}
	
}
