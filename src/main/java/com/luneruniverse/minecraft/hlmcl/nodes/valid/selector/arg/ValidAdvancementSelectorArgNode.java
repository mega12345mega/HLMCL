package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import java.util.ArrayList;
import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.EntitySelectorLimit;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidAdvancementSelectorArgNode extends ValidSelectorArgNode {
	
	private final ValidExprNode<?> name;
	private final ValidExprNode<?> boolValue;
	private final List<ValidSelectorArgNode> criterionValue;
	private final boolean inlineConstants;
	
	private ValidAdvancementSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> name, ValidExprNode<?> boolValue, List<ValidSelectorArgNode> criterionValue, boolean inlineConstants) {
		super(syntax, state);
		this.name = name;
		this.boolValue = boolValue;
		this.criterionValue = criterionValue;
		this.inlineConstants = inlineConstants;
	}
	public ValidAdvancementSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> name, ValidExprNode<?> boolValue) {
		this(syntax, state, name, boolValue, null, false);
	}
	public ValidAdvancementSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> name, List<ValidSelectorArgNode> criterionValue) {
		this(syntax, state, name, null, criterionValue, false);
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + "advancement_selector_arg";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		List<Tree<ValidNode>> children = new ArrayList<>();
		children.add(name.toTree());
		if (boolValue != null) {
			children.add(boolValue.toTree());
		} else {
			for (ValidSelectorArgNode arg : criterionValue)
				children.add(arg.toTree());
		}
		return new Tree<>(this, children);
	}
	
	@Override
	public ValidAdvancementSelectorArgNode simplifyNonConstant() {
		return new ValidAdvancementSelectorArgNode(
				getSyntax(), getState(),
				name.simplify(),
				boolValue == null ? null : boolValue.simplify(),
				criterionValue == null ? null : criterionValue.stream().map(ValidSelectorArgNode::simplify).toList(),
				true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.getMacro().appendArg(name, inlineConstants);
		
		function.getMacro().append("=");
		
		if (boolValue != null) {
			function.getMacro().appendBooleanArg(boolValue, inlineConstants);
		} else {
			function.getMacro().append("{");
			
			for (int i = 0; i < criterionValue.size(); i++) {
				if (i != 0)
					function.getMacro().append(",");
				criterionValue.get(i).compileTo(function);
			}
			
			function.getMacro().append("}");
		}
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		List<ValidSideEffectExprNode<?>> output = new ArrayList<>();
		output.addAll(name.getSideEffects());
		if (boolValue != null) {
			output.addAll(boolValue.getSideEffects());
		} else {
			for (ValidSelectorArgNode arg : criterionValue)
				output.addAll(arg.getSideEffects());
		}
		return output;
	}
	
	@Override
	protected String calcConstant() {
		if (!(name.isConstant() && (boolValue == null || boolValue.isConstant())
				&& (criterionValue == null || criterionValue.stream().allMatch(ValidSelectorArgNode::isConstant)))) {
			return null;
		}
		
		StringBuilder builder = new StringBuilder();
		
		builder.append(name.getConstant().asStringTag().getValue());
		
		builder.append('=');
		
		if (boolValue != null) {
			builder.append(boolValue.getConstant().asByteTag().asBoolean() ? "true" : "false");
		} else {
			builder.append('{');
			
			for (int i = 0; i < criterionValue.size(); i++) {
				if (i != 0)
					builder.append(',');
				builder.append(criterionValue.get(i).getConstant());
			}
			
			builder.append('}');
		}
		
		return builder.toString();
	}
	
	@Override
	public EntitySelectorLimit getEntityLimit() {
		return EntitySelectorLimit.NO_SET;
	}
	
}
