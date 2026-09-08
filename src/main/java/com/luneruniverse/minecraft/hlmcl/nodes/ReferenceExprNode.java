package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.Collections;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import net.querz.nbt.tag.Tag;

public class ReferenceExprNode extends ExprNode {
	
	private final String name;
	
	public ReferenceExprNode(ParserRuleContext ctx, String name) {
		super(ctx);
		this.name = name;
	}
	
	@Override
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		if (!function.hasLocalVar(name))
			problems.addProblem(getCtx(), "Variable is not defined");
	}
	
	@Override
	public ReferenceExprNode simplifyNonConstant(DatapackOutput datapack, FunctionOutput function) {
		return this;
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		function.println("data modify storage hlmcl:data stack append from storage hlmcl:data localvars." + name);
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
	public Type getType(DatapackOutput datapack, FunctionOutput function) {
		if (!function.hasLocalVar(name))
			return AnyType.INSTANCE;
		return function.getLocalVar(name).getType();
	}
	
	@Override
	public boolean isConstant(DatapackOutput datapack, FunctionOutput function) {
		return function.getLocalVar(name).hasKnownValue();
	}
	
	@Override
	public Tag<?> calcConstant(DatapackOutput datapack, FunctionOutput function) {
		return function.getLocalVar(name).getKnownValue();
	}
	
	@Override
	public String toString() {
		return "(reference_expr " + name + ")";
	}
	
}
