package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public abstract class ValidStmtNode extends ValidNode {
	
	public ValidStmtNode(SyntaxNode<?> syntax, FunctionState state) {
		super(syntax, state);
	}
	
	@Override
	public abstract ValidStmtNode simplify();
	
}
