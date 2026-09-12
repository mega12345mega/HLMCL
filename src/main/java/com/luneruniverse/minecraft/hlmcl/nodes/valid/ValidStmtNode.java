package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public abstract class ValidStmtNode extends ValidNode {
	
	public ValidStmtNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state) {
		super(syntax, state);
	}
	
	@Override
	public abstract ValidStmtNode simplify();
	
	@Override
	public abstract List<? extends ValidStmtNode> getSideEffects();
	
}
