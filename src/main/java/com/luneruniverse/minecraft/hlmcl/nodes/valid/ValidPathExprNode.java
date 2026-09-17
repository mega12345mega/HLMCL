package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.StringTag;

public abstract class ValidPathExprNode extends ValidExprNode<StringTag> {
	
	private Optional<String> constantVarName;
	
	public ValidPathExprNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state) {
		super(syntax, state);
	}
	
	@Override
	public ValidPathExprNode simplify() {
		if (isConstant()) {
			return new ValidConstantPathExprNode(
					getSyntax(),
					getState(),
					getSideEffects().stream().<ValidSideEffectExprNode<?>>map(node -> node.simplify()).toList(),
					getConstant());
		}
		
		return simplifyNonConstant();
	}
	@Override
	protected abstract ValidPathExprNode simplifyNonConstant();
	
	@Override
	public Type calcType(Pointer<LocalVarState> state) {
		return PrimitiveType.STRING;
	}
	
	public boolean isVarNameConstant() {
		if (constantVarName == null)
			constantVarName = Optional.ofNullable(calcConstantVarName(getState().branch()));
		
		return constantVarName.isPresent();
	}
	
	public String getConstantVarName() {
		if (constantVarName == null)
			constantVarName = Optional.ofNullable(calcConstantVarName(getState().branch()));
		
		return constantVarName.orElseThrow(AssertionError::new);
	}
	
	protected abstract String calcConstantVarName(Pointer<LocalVarState> state);
	
}
