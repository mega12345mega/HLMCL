package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

import net.querz.nbt.tag.Tag;

public abstract class ExprNode extends Node {
	
	public ExprNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
	@Override
	public ExprNode simplify(DatapackOutput datapack, FunctionOutput function) {
		if (isConstant(datapack, function)) {
			PrimitiveType type = getType(datapack, function);
			Tag<?> value = calcConstant(datapack, function);
			
			if (!hasSideEffects())
				return new LiteralExprNode(getCtx(), type, value);
			
			List<SideEffectExprNode> sideEffects = getSideEffects().stream().map(sideEffect -> sideEffect.simplify(datapack, function)).toList();
			return new LiteralWithSideEffectsExprNode(getCtx(), sideEffects, type, value);
		}
		
		return simplifyNonConstant(datapack, function);
	}
	public abstract ExprNode simplifyNonConstant(DatapackOutput datapack, FunctionOutput function);
	
	@Override
	public abstract List<? extends SideEffectExprNode> getSideEffects();
	
	public abstract PrimitiveType getType(DatapackOutput datapack, FunctionOutput function);
	public abstract boolean isConstant(DatapackOutput datapack, FunctionOutput function);
	public abstract Tag<?> calcConstant(DatapackOutput datapack, FunctionOutput function);
	
}
