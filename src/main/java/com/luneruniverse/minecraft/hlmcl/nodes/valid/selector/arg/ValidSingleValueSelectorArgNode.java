package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import java.util.Collections;
import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nbt.SNBTForm;
import com.luneruniverse.minecraft.hlmcl.nodes.EntitySelectorLimit;
import com.luneruniverse.minecraft.hlmcl.nodes.SelectorArgValueType;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidSingleValueSelectorArgNode extends ValidSelectorArgNode {
	
	private final String name;
	private final boolean not;
	private final ValidExprNode<?> value;
	
	public ValidSingleValueSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, String name, boolean not, ValidExprNode<?> value) {
		super(syntax, state);
		this.name = name;
		this.not = not;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "single_value_selector_arg:" + name + ":" + (not ? "!=" : "=");
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		if (value == null)
			return new Tree<>(this);
		return new Tree<>(this, value.toTree());
	}
	
	@Override
	public ValidSingleValueSelectorArgNode simplifyNonConstant() {
		return new ValidSingleValueSelectorArgNode(getSyntax(), getState(), name, not, value == null ? null : value.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.getMacro().append(name);
		
		function.getMacro().append("=");
		if (not)
			function.getMacro().append("!");
		
		if (value != null) {
			if (SelectorArgValueType.forName(name) == SelectorArgValueType.STRING)
				function.getMacro().appendQuotedStringArg(value);
			else
				function.getMacro().appendArg(value);
		}
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		if (value == null)
			return Collections.emptyList();
		return value.getSideEffects();
	}
	
	@Override
	protected String calcConstant() {
		if (!(value == null || value.isConstant()))
			return null;
		
		String start = name + (not ? "=!" : "=");
		
		if (value == null)
			return start;
		
		if (SelectorArgValueType.forName(name) == SelectorArgValueType.STRING)
			return start + value.getConstant().toString(SNBTForm.MINIMIZED);
		
		return start + Util.toMacroString(value.getConstant());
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
