package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.path.RootFilterPathElement;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public abstract class ValidSelectorNode extends ValidNode {
	
	public ValidSelectorNode(SyntaxNode<?> syntax, FunctionState state) {
		super(syntax, state);
	}
	
	@Override
	public abstract ValidSelectorNode simplify();
	
	@Override
	public boolean hasSideEffects() {
		return !getSideEffects().isEmpty();
	}
	public abstract List<ValidSideEffectExprNode<?>> getSideEffects();
	
	/**
	 * @see RootFilterPathElement
	 */
	public abstract boolean rootBugApplies();
	public abstract Type getEndType();
	public abstract Tag getDefaultEndValue();
	public abstract Optional<Stream<Tag>> getValue();
	public abstract void setValue(Pointer<FunctionState> state, Tag value);
	
}
