package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.Collections;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.Tag;

public class ReferenceExprNode extends ExprNode {
	
	private final String name;
	
	public ReferenceExprNode(ParserRuleContext ctx, String name) {
		super(ctx);
		this.name = name;
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		if (!function.hasLocalVar(name)) {
			problems.addProblem(getCtx(), "Variable is not defined");
			return false;
		}
		return true;
	}
	
	@Override
	public ReferenceExprNode simplifyNonConstant(FunctionOutput function) {
		return this;
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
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
	public Type getType(FunctionOutput function) {
		if (!function.hasLocalVar(name))
			return AnyType.INSTANCE;
		return function.getLocalVar(name).getType();
	}
	
	@Override
	public boolean isConstant(FunctionOutput function) {
		return function.getLocalVar(name).hasKnownValue();
	}
	
	@Override
	public Tag<?> calcConstant(FunctionOutput function) {
		return function.getLocalVar(name).getKnownValue();
	}
	
	@Override
	public String toString() {
		return "(reference_expr " + name + ")";
	}
	
}
