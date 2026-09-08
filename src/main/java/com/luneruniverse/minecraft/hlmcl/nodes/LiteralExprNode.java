package com.luneruniverse.minecraft.hlmcl.nodes;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

import net.querz.nbt.io.SNBTUtil;
import net.querz.nbt.tag.Tag;

public class LiteralExprNode extends ExprNode {
	
	private final PrimitiveType type;
	private final Tag<?> nbt;
	
	public LiteralExprNode(ParserRuleContext ctx, PrimitiveType type, Tag<?> nbt) {
		super(ctx);
		this.type = type;
		this.nbt = nbt;
	}
	
	@Override
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {}
	
	@Override
	public LiteralExprNode simplifyNonConstant(DatapackOutput datapack, FunctionOutput function) {
		throw new AssertionError();
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		try {
			function.println("data modify storage hlmcl:data stack append value " + SNBTUtil.toSNBT(nbt));
		} catch (IOException e) {
			// Impossible
			problems.addProblem(getCtx(), "SNBT writer had an internal error", e);
		}
	}
	
	@Override
	public boolean hasSideEffects() {
		return false;
	}
	
	@Override
	public List<SideEffectExprNode> getSideEffects() {
		return Collections.emptyList();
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
		return "(literal_expr " + type + " " + Util.toSNBT(nbt) + ")";
	}
	
}
