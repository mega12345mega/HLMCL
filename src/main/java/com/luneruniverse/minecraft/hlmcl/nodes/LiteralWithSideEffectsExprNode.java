package com.luneruniverse.minecraft.hlmcl.nodes;

import java.io.IOException;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

import net.querz.nbt.io.SNBTUtil;
import net.querz.nbt.tag.Tag;

public class LiteralWithSideEffectsExprNode extends ExprNode {
	
	private final List<SideEffectExprNode> sideEffects;
	private final PrimitiveType type;
	private final Tag<?> nbt;
	
	public LiteralWithSideEffectsExprNode(ParserRuleContext ctx, List<SideEffectExprNode> sideEffects, PrimitiveType type, Tag<?> nbt) {
		super(ctx);
		this.sideEffects = sideEffects;
		this.type = type;
		this.nbt = nbt;
	}
	
	@Override
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		for (ExprNode sideEffect : sideEffects)
			sideEffect.validate(problems, datapack, function);
	}
	
	@Override
	public LiteralWithSideEffectsExprNode simplifyNonConstant(DatapackOutput datapack, FunctionOutput function) {
		throw new AssertionError();
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		for (ExprNode sideEffect : sideEffects) {
			sideEffect.compileTo(problems, datapack, function);
			function.popStack();
		}
		
		try {
			function.println("data modify storage hlmcl:data stack append value " + SNBTUtil.toSNBT(nbt));
		} catch (IOException e) {
			// Impossible
			problems.addProblem(getCtx(), "SNBT writer had an internal error", e);
		}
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
	public PrimitiveType getType(DatapackOutput datapack, FunctionOutput function) {
		return type;
	}
	
	@Override
	public boolean isConstant(DatapackOutput datapack, FunctionOutput function) {
		return true;
	}
	
	@Override
	public Tag<?> calcConstant(DatapackOutput datapack, FunctionOutput function) {
		return nbt;
	}
	
	@Override
	public String toString() {
		return "(literal_with_side_effects_expr" + sideEffects.stream().map(ExprNode::toString).reduce("", (a, b) -> a + " " + b) + " " + type + " " + Util.toSNBT(nbt) + ")";
	}
	
}
