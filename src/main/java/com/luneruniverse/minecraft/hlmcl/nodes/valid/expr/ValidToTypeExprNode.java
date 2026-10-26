package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nbt.DoubleTag;
import com.luneruniverse.minecraft.hlmcl.nbt.LongTag;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidToTypeExprNode extends ValidExprNode<Tag> {
	
	private final PrimitiveType type;
	private final ValidExprNode<?> expr;
	
	public ValidToTypeExprNode(SyntaxNode<?> syntax, FunctionState state, PrimitiveType type, ValidExprNode<?> expr) {
		super(syntax, state);
		this.type = type;
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "to_type_expr:" + type.getTypeString();
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	protected ValidToTypeExprNode simplifyNonConstant() {
		return new ValidToTypeExprNode(getSyntax(), getState(), type, expr.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		expr.compileTo(function);
		
		Type exprType = expr.getType();
		
		if (type == PrimitiveType.STRING) {
			if (exprType.isAny() || exprType.asPrimitive() == PrimitiveType.LIST || exprType.asPrimitive() == PrimitiveType.COMPOUND)
				function.printInternalFunction("stack/complex_to_string");
			else if (exprType.asPrimitive() != PrimitiveType.STRING)
				function.printInternalFunction("stack/basic_to_string");
			return;
		}
		
		PrimitiveType exprPrimitiveType = exprType.asPrimitive();
		
		if (type == exprPrimitiveType)
			return;
		
		if (type.isNumber() && exprPrimitiveType.isNumber()) {
			if (type == PrimitiveType.FLOAT) {
				function.println("data modify storage hlmcl:data stack[-1] set compute default float {type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}");
			} else if (type == PrimitiveType.DOUBLE && (exprPrimitiveType == PrimitiveType.FLOAT || exprPrimitiveType == PrimitiveType.LONG)) {
				function.println("data modify entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] fall_distance set from storage hlmcl:data stack[-1]");
				function.println("data modify storage hlmcl:data stack[-1] set from entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] fall_distance");
			} else if (type == PrimitiveType.LONG && exprPrimitiveType.isLikeFloat()) {
				function.println("data modify storage hlmcl:data long_array[0] set from storage hlmcl:data stack[-1]");
				function.println("data modify storage hlmcl:data stack[-1] set from storage hlmcl:data long_array[0]");
			} else {
				// Uses compute so floats get truncated rather than floored
				function.println("execute store result storage hlmcl:data stack[-1] " + type.getNumberTypeString() + " 1 run compute default integer {type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}");
			}
			return;
		}
		
		throw new AssertionError();
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return expr.getSideEffects();
	}
	
	@Override
	protected Type calcType() {
		return type;
	}
	
	@Override
	protected Tag calcConstant() {
		if (!expr.isConstant())
			return null;
		
		Type exprType = expr.getType();
		Tag tag = expr.getConstant();
		
		if (type == PrimitiveType.STRING)
			return new StringTag(Util.castToString(exprType, tag));
		
		PrimitiveType exprPrimitiveType = exprType.asPrimitive();
		
		if (type == exprPrimitiveType)
			return tag;
		
		if (type.isNumber() && exprPrimitiveType.isNumber()) {
			if (type == PrimitiveType.LONG)
				return new LongTag(tag.asNumberTag().asLong());
			else if (type == PrimitiveType.DOUBLE)
				return new DoubleTag(tag.asNumberTag().asDouble());
			else if (type.isLikeInt())
				return type.newIntTag(tag.asNumberTag().asInt());
			else if (type.isLikeFloat())
				return type.newFloatTag(tag.asNumberTag().asFloat());
			else
				throw new AssertionError();
		}
		
		throw new AssertionError();
	}
	
}
