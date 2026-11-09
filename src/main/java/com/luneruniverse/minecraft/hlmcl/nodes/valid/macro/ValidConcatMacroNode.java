package com.luneruniverse.minecraft.hlmcl.nodes.valid.macro;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidConcatMacroNode extends ValidMacroNode {
	
	private final List<ValidMacroNode> macros;
	
	public ValidConcatMacroNode(SyntaxNode<?> syntax, FunctionState state, List<ValidMacroNode> macros) {
		super(syntax, state, false);
		this.macros = macros;
	}
	
	@Override
	public String getDefaultName() {
		return "concat_macro";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, macros.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	protected ValidConcatMacroNode simplifyNonConstant() {
		return new ValidConcatMacroNode(getSyntax(), getState(), macros.stream().map(ValidMacroNode::simplify).toList());
	}
	
	@Override
	public void compileTo(MacroOutput macro, boolean inlineConstants, boolean calcConstant) {
		for (ValidMacroNode macroNode : macros)
			macroNode.compileTo(macro, calcConstant);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return macros.stream().flatMap(macro -> macro.getSideEffects().stream()).toList();
	}
	
}
