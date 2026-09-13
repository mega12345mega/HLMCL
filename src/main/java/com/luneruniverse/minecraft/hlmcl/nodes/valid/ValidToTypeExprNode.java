package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.DoubleTag;
import io.github.ensgijs.nbt.tag.LongTag;
import io.github.ensgijs.nbt.tag.NumberTag;
import io.github.ensgijs.nbt.tag.StringTag;
import io.github.ensgijs.nbt.tag.Tag;

public class ValidToTypeExprNode extends ValidExprNode<Tag<?>> {
	
	private final PrimitiveType type;
	private final ValidExprNode<?> expr;
	
	public ValidToTypeExprNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state, PrimitiveType type, ValidExprNode<?> expr) {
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
		
		PrimitiveType inputType = expr.getType().asPrimitive();
		
		if (type == inputType)
			return;
		
		if (type.isNumber() && inputType.isNumber()) {
			if (type == PrimitiveType.FLOAT) {
				function.println("data modify storage hlmcl:data stack[-1] set compute default float {type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}");
			} else if (type == PrimitiveType.DOUBLE && (inputType == PrimitiveType.FLOAT || inputType == PrimitiveType.LONG)) {
				function.println("data modify entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] fall_distance set from storage hlmcl:data stack[-1]");
				function.println("data modify storage hlmcl:data stack[-1] set from entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] fall_distance");
			} else if (type == PrimitiveType.LONG && inputType.isLikeFloat()) {
				function.println("data modify storage hlmcl:data long_array[0] set from storage hlmcl:data stack[-1]");
				function.println("data modify storage hlmcl:data stack[-1] set from storage hlmcl:data long_array[0]");
			} else {
				// Uses compute so floats get truncated rather than floored
				function.println("execute store result storage hlmcl:data stack[-1] " + type.getNumberTypeString() + " 1 run compute default integer {type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}");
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
	public List<? extends ValidSideEffectExprNode<?>> getSideEffects() {
		return expr.getSideEffects();
	}
	
	@Override
	protected Type calcType(Pointer<LocalVarState> state) {
		return type;
	}
	
	@Override
	protected Tag<?> calcConstant(Pointer<LocalVarState> state) {
		if (!expr.isConstant())
			return null;
		
		PrimitiveType inputType = expr.getType().asPrimitive();
		Tag<?> inputTag = expr.getConstant();
		
		if (type == inputType)
			return inputTag;
		
		if (type.isNumber() && inputType.isNumber()) {
			if (type == PrimitiveType.LONG)
				return new LongTag(((NumberTag<?>) inputTag).asLong());
			else if (type == PrimitiveType.DOUBLE)
				return new DoubleTag(((NumberTag<?>) inputTag).asDouble());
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
	
}
