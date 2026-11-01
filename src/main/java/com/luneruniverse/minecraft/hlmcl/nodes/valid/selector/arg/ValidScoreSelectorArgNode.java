package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import java.util.ArrayList;
import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nodes.EntitySelectorLimit;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidScoreSelectorArgNode extends ValidSelectorArgNode {
	
	private final ValidExprNode<?> name;
	private final ValidExprNode<?> min;
	private final boolean range;
	private final ValidExprNode<?> max;
	private final boolean inlineConstants;
	
	private ValidScoreSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> name,
			ValidExprNode<?> min, boolean range, ValidExprNode<?> max, boolean inlineConstants) {
		super(syntax, state);
		this.name = name;
		this.min = min;
		this.range = range;
		this.max = max;
		this.inlineConstants = inlineConstants;
	}
	public ValidScoreSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> name,
			ValidExprNode<?> min, boolean range, ValidExprNode<?> max) {
		this(syntax, state, name, min, range, max, false);
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + "score_selector_arg:"
				+ (range ? (min == null ? "max" : (max == null ? "min" : "bounded")) : "exact");
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		List<Tree<ValidNode>> children = new ArrayList<>();
		children.add(name.toTree());
		if (min != null)
			children.add(min.toTree());
		if (max != null)
			children.add(max.toTree());
		return new Tree<>(this, children);
	}
	
	@Override
	public ValidScoreSelectorArgNode simplifyNonConstant() {
		return new ValidScoreSelectorArgNode(getSyntax(), getState(), name.simplify(),
				min == null ? null : min.simplify(), range, max == null ? null : max.simplify(), true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.getMacro().appendArg(name, inlineConstants);
		
		function.getMacro().append("=");
		
		if (min != null)
			function.getMacro().appendArg(min, inlineConstants);
		
		if (range)
			function.getMacro().append("..");
		
		if (max != null)
			function.getMacro().appendArg(max, inlineConstants);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		List<ValidSideEffectExprNode<?>> output = new ArrayList<>();
		output.addAll(name.getSideEffects());
		if (min != null)
			output.addAll(min.getSideEffects());
		if (max != null)
			output.addAll(max.getSideEffects());
		return output;
	}
	
	@Override
	protected String calcConstant() {
		if (!(name.isConstant() && (min == null || min.isConstant()) && (max == null || max.isConstant())))
			return null;
		
		return name.getConstant().asStringTag().getValue() + "=" + (min == null ? "" : Util.toMacroString(min.getConstant()))
				+ (range ? ".." : "") + (max == null ? "" : Util.toMacroString(max.getConstant()));
	}
	
	@Override
	public EntitySelectorLimit getEntityLimit() {
		return EntitySelectorLimit.NO_SET;
	}
	
}
