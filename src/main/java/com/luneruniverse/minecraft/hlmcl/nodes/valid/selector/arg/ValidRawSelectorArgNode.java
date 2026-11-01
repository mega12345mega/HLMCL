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
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidRawSelectorArgNode extends ValidSelectorArgNode {
	
	private final ValidExprNode<?> name;
	private final boolean not;
	private final ValidExprNode<?> value;
	private final boolean inlineConstants;
	
	private ValidRawSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> name, boolean not, ValidExprNode<?> value, boolean inlineConstants) {
		super(syntax, state);
		this.name = name;
		this.not = not;
		this.value = value;
		this.inlineConstants = inlineConstants;
	}
	public ValidRawSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> name, boolean not, ValidExprNode<?> value) {
		this(syntax, state, name, not, value, false);
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + "raw_selector_arg:" + (not ? "!=" : "=");
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		if (name == null)
			return new Tree<>(this, value.toTree());
		return new Tree<>(this, name.toTree(), value.toTree());
	}
	
	@Override
	public ValidRawSelectorArgNode simplifyNonConstant() {
		return new ValidRawSelectorArgNode(getSyntax(), getState(), name == null ? null : name.simplify(), not, value.simplify(), true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		if (name != null) {
			function.getMacro().appendArg(name, inlineConstants);
			
			function.getMacro().append("=");
			if (not)
				function.getMacro().append("!");
		}
		
		function.getMacro().appendArg(value, inlineConstants);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		if (name == null)
			return value.getSideEffects();
		return Stream.concat(name.getSideEffects().stream(), value.getSideEffects().stream()).toList();
	}
	
	@Override
	protected String calcConstant() {
		if (!((name == null || name.isConstant()) && value.isConstant()))
			return null;
		
		if (name == null)
			return Util.toMacroString(value.getConstant());
		
		return name.getConstant().asStringTag().getValue() + (not ? "=!" : "=") + Util.toMacroString(value.getConstant());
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
