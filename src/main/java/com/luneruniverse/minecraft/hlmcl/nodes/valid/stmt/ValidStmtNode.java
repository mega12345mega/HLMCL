package com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt;

import com.luneruniverse.minecraft.hlmcl.ReturnPossibilities;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public abstract class ValidStmtNode extends ValidNode {
	
	private ReturnPossibilities returnPossibilities;
	
	public ValidStmtNode(SyntaxNode<?> syntax, FunctionState state) {
		super(syntax, state);
	}
	
	@Override
	public abstract ValidStmtNode simplify();
	
	public ReturnPossibilities getReturnPossibilities() {
		if (returnPossibilities == null)
			returnPossibilities = calcReturnPossibilities();
		
		return returnPossibilities;
	}
	
	protected abstract ReturnPossibilities calcReturnPossibilities();
	
}
