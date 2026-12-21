package com.luneruniverse.minecraft.hlmcl.nodes.valid.macro;

import java.util.List;
import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public abstract class ValidMacroNode extends ValidNode {
	
	private boolean inlineConstants;
	private Optional<String> rawConstant;
	private Optional<String> stringConstant;
	
	public ValidMacroNode(SyntaxNode<?> syntax, FunctionState state, boolean inlineConstants) {
		super(syntax, state);
		this.inlineConstants = inlineConstants;
	}
	
	@Override
	public Tree toTree() {
		return Tree.builder(toDefaultTree())
				.attr("inline_constants", inlineConstants)
				.build();
	}
	protected abstract Tree toDefaultTree();
	
	@Override
	public ValidMacroNode simplify() {
		if (isConstant(false) && isConstant(true)) {
			return new ValidConstantMacroNode(
					getSyntax(),
					getState(),
					getSideEffects().stream().<ValidSideEffectExprNode<?>>map(node -> node.simplify()).toList(),
					getConstant(false),
					getConstant(true));
		}
		
		return simplifyNonConstant();
	}
	protected abstract ValidMacroNode simplifyNonConstant();
	
	@Override
	public void compileTo(FunctionOutput function) {
		compileTo(function.getMacro(), inlineConstants);
	}
	public void compileTo(MacroOutput macro, boolean calcConstant) {
		compileTo(macro, inlineConstants || calcConstant, calcConstant);
	}
	protected abstract void compileTo(MacroOutput macro, boolean inlineConstants, boolean calcConstant);
	
	@Override
	public boolean hasSideEffects() {
		return !getSideEffects().isEmpty();
	}
	public abstract List<ValidSideEffectExprNode<?>> getSideEffects();
	
	public boolean isConstant(boolean withinString) {
		return initConstant(withinString).isPresent();
	}
	
	public String getConstant(boolean withinString) {
		return initConstant(withinString).orElseThrow(AssertionError::new);
	}
	
	public String getConstantOrNull(boolean withinString) {
		return initConstant(withinString).orElse(null);
	}
	
	private Optional<String> initConstant(boolean withinString) {
		if (!withinString) {
			if (rawConstant == null)
				rawConstant = Optional.ofNullable(calcConstant(false));
			return rawConstant;
		} else {
			if (stringConstant == null)
				stringConstant = Optional.ofNullable(calcConstant(true));
			return stringConstant;
		}
	}
	
	private String calcConstant(boolean withinString) {
		MacroOutput macro = MacroOutput.newConstantOutput(withinString);
		compileTo(macro, true);
		if (macro.isConstant())
			return macro.getContents();
		return null;
	}
	
}
