package com.luneruniverse.minecraft.hlmcl.nodes.valid.macro;

import java.util.List;
import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public abstract class ValidMacroNode extends ValidNode {
	
	private boolean inlineConstants;
	private Optional<String> constant;
	
	public ValidMacroNode(SyntaxNode<?> syntax, FunctionState state, boolean inlineConstants) {
		super(syntax, state);
		this.inlineConstants = inlineConstants;
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + getDefaultName();
	}
	protected abstract String getDefaultName();
	
	@Override
	public ValidMacroNode simplify() {
		if (isConstant()) {
			return new ValidConstantMacroNode(
					getSyntax(),
					getState(),
					getSideEffects().stream().<ValidSideEffectExprNode<?>>map(node -> node.simplify()).toList(),
					getConstant());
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
	
	public boolean isConstant() {
		if (constant == null)
			constant = Optional.ofNullable(calcConstant());
		
		return constant.isPresent();
	}
	
	public String getConstant() {
		if (constant == null)
			constant = Optional.ofNullable(calcConstant());
		
		return constant.orElseThrow(AssertionError::new);
	}
	
	public String getConstantOrNull() {
		if (constant == null)
			constant = Optional.ofNullable(calcConstant());
		
		return constant.orElse(null);
	}
	
	private String calcConstant() {
		MacroOutput macro = MacroOutput.newRawOutput();
		compileTo(macro, true);
		if (macro.isConstant())
			return macro.getContents();
		return null;
	}
	
}
