package com.luneruniverse.minecraft.hlmcl.nodes.valid.macro;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidConstantMacroNode extends ValidMacroNode {
	
	private final List<ValidSideEffectExprNode<?>> sideEffects;
	private final String rawValue;
	private final String stringValue;
	
	public ValidConstantMacroNode(SyntaxNode<?> syntax, FunctionState state, List<ValidSideEffectExprNode<?>> sideEffects, String rawValue, String stringValue) {
		super(syntax, state, false);
		this.sideEffects = sideEffects;
		this.rawValue = rawValue;
		this.stringValue = stringValue;
	}
	
	@Override
	public String getDefaultName() {
		return "constant_macro:" + rawValue + ":" + stringValue;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, sideEffects.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	protected ValidMacroNode simplifyNonConstant() {
		throw new AssertionError();
	}
	
	@Override
	public void compileTo(MacroOutput macro, boolean inlineConstants, boolean calcConstant) {
		for (ValidSideEffectExprNode<?> sideEffect : sideEffects)
			macro.appendSideEffect(sideEffect);
		
		macro.append(macro.isWithinString() ? stringValue : rawValue);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return sideEffects;
	}
	
}
