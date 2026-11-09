package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import java.util.List;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nodes.EntitySelectorLimit;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidRawSelectorArgNode extends ValidSelectorArgNode {
	
	private final ValidExprNode<?> name;
	private final boolean not;
	private final ValidExprNode<?> value;
	
	private ValidRawSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> name, boolean not, ValidExprNode<?> value, boolean inlineConstants) {
		super(syntax, state, inlineConstants);
		this.name = name;
		this.not = not;
		this.value = value;
	}
	public ValidRawSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> name, boolean not, ValidExprNode<?> value) {
		this(syntax, state, name, not, value, false);
	}
	
	@Override
	public String getDefaultName() {
		return "raw_selector_arg:" + (not ? "!=" : "=");
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		if (name == null)
			return new Tree<>(this, value.toTree());
		return new Tree<>(this, name.toTree(), value.toTree());
	}
	
	@Override
	protected ValidRawSelectorArgNode simplifyNonConstant() {
		return new ValidRawSelectorArgNode(getSyntax(), getState(), name == null ? null : name.simplify(), not, value.simplify(), true);
	}
	
	@Override
	public void compileTo(MacroOutput macro, boolean inlineConstants, boolean calcConstant) {
		if (name != null) {
			macro.appendArg(name, inlineConstants);
			
			macro.append("=");
			if (not)
				macro.append("!");
		}
		
		macro.appendArg(value, inlineConstants);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		if (name == null)
			return value.getSideEffects();
		return Stream.concat(name.getSideEffects().stream(), value.getSideEffects().stream()).toList();
	}
	
	@Override
	public EntitySelectorLimit getEntityLimit() {
		if (not)
			return EntitySelectorLimit.NO_SET;
		
		if (name == null) {
			if (!value.isConstant())
				return EntitySelectorLimit.MAY_SET;
			
			return ValidConstantSelectorArgNode.getEntityLimit(value.getConstant().asStringTag().getValue());
		}
		
		if (!name.isConstant()) {
			if (!value.isConstant())
				return EntitySelectorLimit.MAY_SET;
			
			return switch (ValidConstantSelectorArgNode.getEntityLimit("limit=" + Util.toMacroString(value.getConstant()))) {
				case SET_1 -> EntitySelectorLimit.MAY_SET;
				case SET_NOT_1 -> EntitySelectorLimit.NO_SET;
				case MAY_SET -> EntitySelectorLimit.MAY_SET;
				case NO_SET -> EntitySelectorLimit.NO_SET;
			};
		}
		
		if (!name.getConstant().asStringTag().getValue().equals("limit"))
			return EntitySelectorLimit.NO_SET;
		
		if (!value.isConstant())
			return EntitySelectorLimit.MAY_SET;
		
		return ValidConstantSelectorArgNode.getEntityLimit("limit=" + Util.toMacroString(value.getConstant()));
	}
	
}
