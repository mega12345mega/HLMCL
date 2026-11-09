package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.EntitySelectorLimit;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

public class ValidConstantSelectorArgNode extends ValidSelectorArgNode {
	
	public static EntitySelectorLimit getEntityLimit(String arg) {
		StringReader reader = new StringReader(arg);
		
		reader.skipWhitespace();
		
		if (!reader.readUnquotedString().equals("limit"))
			return EntitySelectorLimit.NO_SET;
		
		reader.skipWhitespace();
		
		if (!reader.canRead() || reader.read() != '=')
			return EntitySelectorLimit.NO_SET;
		
		reader.skipWhitespace();
		
		EntitySelectorLimit output;
		
		try {
			output = (reader.readInt() == 1 ? EntitySelectorLimit.SET_1 : EntitySelectorLimit.SET_NOT_1);
		} catch (CommandSyntaxException e) {
			return EntitySelectorLimit.NO_SET;
		}
		
		reader.skipWhitespace();
		
		if (reader.canRead())
			return EntitySelectorLimit.NO_SET;
		
		return output;
	}
	
	private final List<ValidSideEffectExprNode<?>> sideEffects;
	private final String value;
	
	public ValidConstantSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, List<ValidSideEffectExprNode<?>> sideEffects, String value) {
		super(syntax, state, false);
		this.sideEffects = sideEffects;
		this.value = value;
	}
	
	@Override
	public String getDefaultName() {
		return "constant_selector_arg:" + value;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, sideEffects.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	protected ValidSelectorArgNode simplifyNonConstant() {
		throw new AssertionError();
	}
	
	@Override
	public void compileTo(MacroOutput macro, boolean inlineConstants, boolean calcConstant) {
		for (ValidSideEffectExprNode<?> sideEffect : sideEffects)
			macro.appendSideEffect(sideEffect);
		
		macro.append(value);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return sideEffects;
	}
	
	@Override
	public EntitySelectorLimit getEntityLimit() {
		return getEntityLimit(value);
	}
	
}
