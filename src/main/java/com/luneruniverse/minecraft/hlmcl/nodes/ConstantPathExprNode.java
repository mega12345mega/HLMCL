package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;
import java.util.Optional;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.PathInfo;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

import io.github.ensgijs.nbt.tag.StringTag;

public class ConstantPathExprNode extends PathExprNode {
	
	private final List<SideEffectExprNode> sideEffects;
	private final StringTag path;
	
	public ConstantPathExprNode(ParserRuleContext ctx, List<SideEffectExprNode> sideEffects, StringTag path) {
		super(ctx);
		this.sideEffects = sideEffects;
		this.path = path;
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		boolean valid = true;
		for (ExprNode sideEffect : sideEffects)
			valid &= sideEffect.validate(problems, function);
		return valid;
	}
	
	@Override
	public PathExprNode simplifyNonConstant(FunctionOutput function) {
		throw new AssertionError();
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		for (ExprNode sideEffect : sideEffects) {
			sideEffect.compileTo(function);
			function.printPopStack();
		}
		
		function.println("data modify storage hlmcl:data stack append value " + Util.toSNBT(path));
	}
	
	@Override
	public boolean hasSideEffects() {
		return !sideEffects.isEmpty();
	}
	
	@Override
	public List<? extends SideEffectExprNode> getSideEffects() {
		return sideEffects;
	}
	
	@Override
	public boolean isConstant(FunctionOutput function) {
		return true;
	}
	
	@Override
	public StringTag calcConstant(FunctionOutput function) {
		return path;
	}
	
	@Override
	public Optional<String> calcVarName(FunctionOutput function) {
		return Optional.ofNullable(PathInfo.forAlreadyValidated(function, this).varName());
	}
	
	@Override
	public String toString() {
		return "(constant_path_expr" + sideEffects.stream().map(ExprNode::toString).reduce("", (a, b) -> a + " " + b) + " " + Util.toSNBT(path) + ")";
	}
	
}
