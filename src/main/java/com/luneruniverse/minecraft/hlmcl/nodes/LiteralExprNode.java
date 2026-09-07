package com.luneruniverse.minecraft.hlmcl.nodes;

import java.io.IOException;
import java.util.Optional;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.ProblemList;
import com.luneruniverse.minecraft.hlmcl.Util;

import net.querz.nbt.io.SNBTUtil;
import net.querz.nbt.tag.Tag;

public class LiteralExprNode extends ExprNode {
	
	private final PrimitiveType type;
	private final Tag<?> nbt;
	
	public LiteralExprNode(ParserRuleContext context, PrimitiveType type, Tag<?> nbt) {
		super(context);
		this.type = type;
		this.nbt = nbt;
	}
	
	@Override
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {}
	
	@Override
	public PrimitiveType getType(DatapackOutput datapack, FunctionOutput function) {
		return type;
	}
	
	@Override
	public Optional<Tag<?>> preCompute(DatapackOutput datapack, FunctionOutput function) {
		return Optional.of(nbt);
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		try {
			function.println("data modify storage hlmcl:data stack append value " + SNBTUtil.toSNBT(nbt));
		} catch (IOException e) {
			// Impossible
			problems.addProblem(getContext(), "SNBT writer had an internal error", e);
		}
	}
	
	@Override
	public String toString() {
		return "(literal_expr " + type + " " + Util.toSNBT(nbt) + ")";
	}
	
}
