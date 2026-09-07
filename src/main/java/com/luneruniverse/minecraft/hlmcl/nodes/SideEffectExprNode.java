package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;

public abstract class SideEffectExprNode extends ExprNode {
	
	public SideEffectExprNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
	@Override
	public SideEffectExprNode simplify(DatapackOutput datapack, FunctionOutput function) {
		return simplifyNonConstant(datapack, function);
	}
	
	@Override
	public abstract SideEffectExprNode simplifyNonConstant(DatapackOutput datapack, FunctionOutput function);
	
	@Override
	public boolean hasSideEffects() {
		return true;
	}
	
	@Override
	public List<SideEffectExprNode> getSideEffects() {
		return List.of(this);
	}
	
}
