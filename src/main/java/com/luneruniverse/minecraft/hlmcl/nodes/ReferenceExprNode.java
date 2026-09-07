package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.Optional;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.ProblemList;

import net.querz.nbt.tag.Tag;

public class ReferenceExprNode extends ExprNode {
	
	private final String name;
	
	public ReferenceExprNode(ParserRuleContext context, String name) {
		super(context);
		this.name = name;
	}
	
	@Override
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		if (!function.hasLocalVar(name))
			problems.addProblem(getContext(), "Variable is not defined");
	}
	
	@Override
	public PrimitiveType getType(DatapackOutput datapack, FunctionOutput function) {
		if (!function.hasLocalVar(name))
			return PrimitiveType.INT;
		return function.getLocalVarType(name);
	}
	
	@Override
	public Optional<Tag<?>> preCompute(DatapackOutput datapack, FunctionOutput function) {
		return Optional.empty();
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		function.println("data modify storage hlmcl:data stack append from storage hlmcl:data localvars." + name);
	}
	
	@Override
	public String toString() {
		return "(reference_expr " + name + ")";
	}
	
}
