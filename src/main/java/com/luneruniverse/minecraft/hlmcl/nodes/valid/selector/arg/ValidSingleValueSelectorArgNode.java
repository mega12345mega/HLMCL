package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import java.util.Collections;
import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.EntitySelectorLimit;
import com.luneruniverse.minecraft.hlmcl.nodes.SelectorArgValueType;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidSingleValueSelectorArgNode extends ValidSelectorArgNode {
	
	private final String name;
	private final boolean not;
	private final ValidExprNode<?> value;
	
	public ValidSingleValueSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, String name, boolean not, ValidExprNode<?> value) {
		super(syntax, state, false);
		this.name = name;
		this.not = not;
		this.value = value;
	}
	
	@Override
	public String getDefaultName() {
		return "single_value_selector_arg:" + name + ":" + (not ? "!=" : "=");
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		if (value == null)
			return new Tree<>(this);
		return new Tree<>(this, value.toTree());
	}
	
	@Override
	protected ValidSingleValueSelectorArgNode simplifyNonConstant() {
		return new ValidSingleValueSelectorArgNode(getSyntax(), getState(), name, not, value == null ? null : value.simplify());
	}
	
	@Override
	public void compileTo(MacroOutput macro, boolean inlineConstants, boolean calcConstant) {
		macro.append(name);
		
		macro.append("=");
		if (not)
			macro.append("!");
		
		if (value != null) {
			if (SelectorArgValueType.forName(name) == SelectorArgValueType.STRING)
				macro.appendQuotedStringArg(value, inlineConstants);
			else
				macro.appendArg(value, inlineConstants);
		}
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		if (value == null)
			return Collections.emptyList();
		return value.getSideEffects();
	}
	
	@Override
	public EntitySelectorLimit getEntityLimit() {
		if (!name.equals("limit"))
			return EntitySelectorLimit.NO_SET;
		
		if (!value.isConstant())
			return EntitySelectorLimit.MAY_SET;
		
		return value.getConstant().asNumberTag().asLong() == 1 ? EntitySelectorLimit.SET_1 : EntitySelectorLimit.SET_NOT_1;
	}
	
}
