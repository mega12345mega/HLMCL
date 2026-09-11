package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;
import java.util.Optional;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

import io.github.ensgijs.nbt.tag.StringTag;

public abstract class PathExprNode extends ExprNode {
	
	public PathExprNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
	@Override
	public PathExprNode simplify(FunctionOutput function) {
		if (isConstant(function)) {
			StringTag path = calcConstant(function);
			List<SideEffectExprNode> sideEffects = getSideEffects().stream().map(sideEffect -> sideEffect.simplify(function)).toList();
			return new ConstantPathExprNode(getCtx(), sideEffects, path);
		}
		
		return simplifyNonConstant(function);
	}
	
	@Override
	public abstract PathExprNode simplifyNonConstant(FunctionOutput function);
	
	@Override
	public PrimitiveType getType(FunctionOutput function) {
		return PrimitiveType.STRING;
	}
	
	@Override
	public abstract StringTag calcConstant(FunctionOutput function);
	
	/**
	 * Only called if validated
	 */
	public abstract Optional<String> calcVarName(FunctionOutput function);
	
}
