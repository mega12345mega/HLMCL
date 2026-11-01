package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import java.util.List;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.EntitySelectorLimit;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidAdvancementCriterionSelectorArgNode extends ValidSelectorArgNode {
	
	private final ValidExprNode<?> criterion;
	private final ValidExprNode<?> value;
	private final boolean inlineConstants;
	
	private ValidAdvancementCriterionSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> criterion, ValidExprNode<?> value, boolean inlineConstants) {
		super(syntax, state);
		this.criterion = criterion;
		this.value = value;
		this.inlineConstants = inlineConstants;
	}
	public ValidAdvancementCriterionSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> criterion, ValidExprNode<?> value) {
		this(syntax, state, criterion, value, false);
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + "advancement_criterion_selector_arg";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, criterion.toTree(), value.toTree());
	}
	
	@Override
	public ValidAdvancementCriterionSelectorArgNode simplifyNonConstant() {
		return new ValidAdvancementCriterionSelectorArgNode(getSyntax(), getState(), criterion.simplify(), value.simplify(), true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.getMacro().appendArg(criterion, inlineConstants);
		function.getMacro().append("=");
		function.getMacro().appendBooleanArg(value, inlineConstants);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return Stream.concat(criterion.getSideEffects().stream(), value.getSideEffects().stream()).toList();
	}
	
	@Override
	protected String calcConstant() {
		if (!(criterion.isConstant() && value.isConstant()))
			return null;
		
		return criterion.getConstant().asStringTag().getValue() + "=" + (value.getConstant().asByteTag().asBoolean() ? "true" : "false");
	}
	
	@Override
	public EntitySelectorLimit getEntityLimit() {
		return EntitySelectorLimit.NO_SET;
	}
	
}
