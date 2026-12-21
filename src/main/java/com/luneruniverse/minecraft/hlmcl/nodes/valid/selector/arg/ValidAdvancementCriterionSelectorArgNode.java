package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import java.util.List;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.EntitySelectorLimit;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidAdvancementCriterionSelectorArgNode extends ValidSelectorArgNode {
	
	private final ValidExprNode<?> criterion;
	private final ValidExprNode<?> value;
	
	private ValidAdvancementCriterionSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> criterion, ValidExprNode<?> value, boolean inlineConstants) {
		super(syntax, state, inlineConstants);
		this.criterion = criterion;
		this.value = value;
	}
	public ValidAdvancementCriterionSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> criterion, ValidExprNode<?> value) {
		this(syntax, state, criterion, value, false);
	}
	
	@Override
	public Tree toDefaultTree() {
		return Tree.builder("advancement_criterion_selector_arg")
				.child("criterion", criterion)
				.child("value", value)
				.build();
	}
	
	@Override
	protected ValidAdvancementCriterionSelectorArgNode simplifyNonConstant() {
		return new ValidAdvancementCriterionSelectorArgNode(getSyntax(), getState(), criterion.simplify(), value.simplify(), true);
	}
	
	@Override
	public void compileTo(MacroOutput macro, boolean inlineConstants, boolean calcConstant) {
		macro.appendArg(criterion, inlineConstants);
		macro.append("=");
		macro.appendBooleanArg(value, inlineConstants);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return Stream.concat(criterion.getSideEffects().stream(), value.getSideEffects().stream()).toList();
	}
	
	@Override
	public EntitySelectorLimit getEntityLimit() {
		return EntitySelectorLimit.NO_SET;
	}
	
}
