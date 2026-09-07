package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;

import net.querz.nbt.tag.Tag;

public abstract class ExprNode extends Node {
	
	public ExprNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
	@Override
	public ExprNode simplify(DatapackOutput datapack, FunctionOutput function) {
		if (isConstant(datapack, function))
			return new LiteralExprNode(getCtx(), getType(datapack, function), calcConstant(datapack, function));
		return simplifyNonConstant(datapack, function);
	}
	public abstract ExprNode simplifyNonConstant(DatapackOutput datapack, FunctionOutput function);
	
	public abstract PrimitiveType getType(DatapackOutput datapack, FunctionOutput function);
	public abstract boolean isConstant(DatapackOutput datapack, FunctionOutput function);
	public abstract Tag<?> calcConstant(DatapackOutput datapack, FunctionOutput function);
	
}
