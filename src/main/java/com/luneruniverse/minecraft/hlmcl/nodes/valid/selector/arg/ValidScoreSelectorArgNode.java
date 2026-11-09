package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import java.util.ArrayList;
import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.EntitySelectorLimit;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidScoreSelectorArgNode extends ValidSelectorArgNode {
	
	private final ValidExprNode<?> name;
	private final ValidExprNode<?> min;
	private final boolean range;
	private final ValidExprNode<?> max;
	
	private ValidScoreSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> name,
			ValidExprNode<?> min, boolean range, ValidExprNode<?> max, boolean inlineConstants) {
		super(syntax, state, inlineConstants);
		this.name = name;
		this.min = min;
		this.range = range;
		this.max = max;
	}
	public ValidScoreSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> name,
			ValidExprNode<?> min, boolean range, ValidExprNode<?> max) {
		this(syntax, state, name, min, range, max, false);
	}
	
	@Override
	public String getDefaultName() {
		return "score_selector_arg:" + (range ? (min == null ? "max" : (max == null ? "min" : "bounded")) : "exact");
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
	protected ValidScoreSelectorArgNode simplifyNonConstant() {
		return new ValidScoreSelectorArgNode(getSyntax(), getState(), name.simplify(),
				min == null ? null : min.simplify(), range, max == null ? null : max.simplify(), true);
	}
	
	@Override
	public void compileTo(MacroOutput macro, boolean inlineConstants, boolean calcConstant) {
		macro.appendArg(name, inlineConstants);
		
		macro.append("=");
		
		if (min != null)
			macro.appendArg(min, inlineConstants);
		
		if (range)
			macro.append("..");
		
		if (max != null)
			macro.appendArg(max, inlineConstants);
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
	public EntitySelectorLimit getEntityLimit() {
		return EntitySelectorLimit.NO_SET;
	}
	
}
