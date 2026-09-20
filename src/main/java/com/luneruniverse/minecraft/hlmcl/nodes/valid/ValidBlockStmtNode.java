package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidBlockStmtNode extends ValidStmtNode {
	
	private final List<ValidStmtNode> stmts;
	
	public ValidBlockStmtNode(SyntaxNode<?> syntax, FunctionState state, List<ValidStmtNode> stmts) {
		super(syntax, state);
		this.stmts = stmts;
	}
	
	@Override
	public String getName() {
		return "block_stmt";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, stmts.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	public ValidBlockStmtNode simplify() {
		return new ValidBlockStmtNode(getSyntax(), getState(), stmts.stream()
				.filter(ValidStmtNode::hasSideEffects).map(ValidStmtNode::simplify).toList());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		for (ValidStmtNode stmt : stmts)
			stmt.compileTo(function);
	}
	
	@Override
	public boolean hasSideEffects() {
		return stmts.stream().anyMatch(ValidStmtNode::hasSideEffects);
	}
	
}
