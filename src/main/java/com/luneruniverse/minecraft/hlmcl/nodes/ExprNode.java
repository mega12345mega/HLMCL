package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.Tag;

public abstract class ExprNode extends Node {
	
	public ExprNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
	@Override
	public ExprNode simplify(FunctionOutput function) {
		if (isConstant(function)) {
			Type type = getType(function);
			Tag<?> value = calcConstant(function);
			
			if (!hasSideEffects())
				return new LiteralExprNode(getCtx(), type, value);
			
			List<SideEffectExprNode> sideEffects = getSideEffects().stream().map(sideEffect -> sideEffect.simplify(function)).toList();
			return new LiteralWithSideEffectsExprNode(getCtx(), sideEffects, type, value);
		}
		
		return simplifyNonConstant(function);
	}
	public abstract ExprNode simplifyNonConstant(FunctionOutput function);
	
	@Override
	public abstract List<? extends SideEffectExprNode> getSideEffects();
	
	/**
	 * Only called if validated
	 */
	public abstract Type getType(FunctionOutput function);
	/**
	 * Only called if validated
	 */
	public abstract boolean isConstant(FunctionOutput function);
	/**
	 * Only called if validated
	 */
	public abstract Tag<?> calcConstant(FunctionOutput function);
	
}
