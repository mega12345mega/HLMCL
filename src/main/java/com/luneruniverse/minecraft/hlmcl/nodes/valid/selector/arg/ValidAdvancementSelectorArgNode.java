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

public class ValidAdvancementSelectorArgNode extends ValidSelectorArgNode {
	
	private final ValidExprNode<?> name;
	private final ValidExprNode<?> boolValue;
	private final List<ValidSelectorArgNode> criterionValue;
	
	private ValidAdvancementSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> name, ValidExprNode<?> boolValue, List<ValidSelectorArgNode> criterionValue, boolean inlineConstants) {
		super(syntax, state, inlineConstants);
		this.name = name;
		this.boolValue = boolValue;
		this.criterionValue = criterionValue;
	}
	public ValidAdvancementSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> name, ValidExprNode<?> boolValue) {
		this(syntax, state, name, boolValue, null, false);
	}
	public ValidAdvancementSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> name, List<ValidSelectorArgNode> criterionValue) {
		this(syntax, state, name, null, criterionValue, false);
	}
	
	@Override
	public String getDefaultName() {
		return "advancement_selector_arg";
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
	protected ValidAdvancementSelectorArgNode simplifyNonConstant() {
		return new ValidAdvancementSelectorArgNode(
				getSyntax(), getState(),
				name.simplify(),
				boolValue == null ? null : boolValue.simplify(),
				criterionValue == null ? null : criterionValue.stream().map(ValidSelectorArgNode::simplify).toList(),
				true);
	}
	
	@Override
	public void compileTo(MacroOutput macro, boolean inlineConstants, boolean calcConstant) {
		macro.appendArg(name, inlineConstants);
		
		macro.append("=");
		
		if (boolValue != null) {
			macro.appendBooleanArg(boolValue, inlineConstants);
		} else {
			macro.append("{");
			
			for (int i = 0; i < criterionValue.size(); i++) {
				if (i != 0)
					macro.append(",");
				criterionValue.get(i).compileTo(macro, calcConstant);
			}
			
			macro.append("}");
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
	public EntitySelectorLimit getEntityLimit() {
		return EntitySelectorLimit.NO_SET;
	}
	
}
