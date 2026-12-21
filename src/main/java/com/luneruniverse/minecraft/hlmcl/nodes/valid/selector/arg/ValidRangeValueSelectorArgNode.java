package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import java.util.ArrayList;
import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.EntitySelectorLimit;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidRangeValueSelectorArgNode extends ValidSelectorArgNode {
	
	private final String name;
	private final ValidExprNode<?> min;
	private final ValidExprNode<?> max;
	
	private ValidRangeValueSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, String name, ValidExprNode<?> min, ValidExprNode<?> max, boolean inlineConstants) {
		super(syntax, state, inlineConstants);
		this.name = name;
		this.min = min;
		this.max = max;
	}
	public ValidRangeValueSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, String name, ValidExprNode<?> min, ValidExprNode<?> max) {
		this(syntax, state, name, min, max, false);
	}
	
	@Override
	public Tree toDefaultTree() {
		return Tree.builder("range_value_selector_arg")
				.attr("name", name)
				.child("min", min)
				.child("max", max)
				.build();
	}
	
	@Override
	protected ValidRangeValueSelectorArgNode simplifyNonConstant() {
		return new ValidRangeValueSelectorArgNode(getSyntax(), getState(), name, min == null ? null : min.simplify(), max == null ? null : max.simplify(), true);
	}
	
	@Override
	public void compileTo(MacroOutput macro, boolean inlineConstants, boolean calcConstant) {
		macro.append(name);
		
		macro.append("=");
		
		if (min != null)
			macro.appendArg(min, inlineConstants);
		
		macro.append("..");
		
		if (max != null)
			macro.appendArg(max, inlineConstants);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		List<ValidSideEffectExprNode<?>> output = new ArrayList<>();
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
