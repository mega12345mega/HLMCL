package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.Tag;

public class LiteralWithSideEffectsExprNode extends ExprNode {
	
	private final List<SideEffectExprNode> sideEffects;
	private final Type type;
	private final Tag<?> nbt;
	
	public LiteralWithSideEffectsExprNode(ParserRuleContext ctx, List<SideEffectExprNode> sideEffects, Type type, Tag<?> nbt) {
		super(ctx);
		this.sideEffects = sideEffects;
		this.type = type;
		this.nbt = nbt;
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		boolean valid = true;
		for (ExprNode sideEffect : sideEffects)
			valid &= sideEffect.validate(problems, function);
		return valid;
	}
	
	@Override
	public LiteralWithSideEffectsExprNode simplifyNonConstant(FunctionOutput function) {
		throw new AssertionError();
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		for (ExprNode sideEffect : sideEffects) {
			sideEffect.compileTo(function);
			function.printPopStack();
		}
		
		function.println("data modify storage hlmcl:data stack append value " + Util.toSNBT(nbt));
	}
	
	@Override
	public boolean hasSideEffects() {
		return true;
	}
	
	@Override
	public List<SideEffectExprNode> getSideEffects() {
		return sideEffects;
	}
	
	@Override
	public Type getType(FunctionOutput function) {
		return type;
	}
	
	@Override
	public boolean isConstant(FunctionOutput function) {
		return true;
	}
	
	@Override
	public Tag<?> calcConstant(FunctionOutput function) {
		return nbt;
	}
	
	@Override
	public String toString() {
		return "(literal_with_side_effects_expr" + sideEffects.stream().map(ExprNode::toString).reduce("", (a, b) -> a + " " + b) + " " + type + " " + Util.toSNBT(nbt) + ")";
	}
	
}
