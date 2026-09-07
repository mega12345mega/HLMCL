package com.luneruniverse.minecraft.hlmcl.nodes;

import java.io.IOException;
import java.util.Optional;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.MCFFile;
import com.luneruniverse.minecraft.hlmcl.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.ProblemList;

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
	public void validate(ProblemList problems) {}
	
	@Override
	public PrimitiveType getType() {
		return type;
	}
	
	@Override
	public Optional<Tag<?>> preCompute() {
		return Optional.of(nbt);
	}
	
	@Override
	public void compileTo(MCFFile file) {
		try {
			file.println("data modify storage hlmcl:data stack append value " + SNBTUtil.toSNBT(nbt));
		} catch (IOException e) {
			// Impossible
			file.getProblems().addProblem(getContext(), "SNBT writer had an internal error", e);
		}
	}
	
	@Override
	public String toString() {
		return "literal_expr";
	}
	
}
