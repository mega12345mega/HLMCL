package com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.ReturnPossibilities;
import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidGroupStmtNode extends ValidStmtNode {
	
	private final List<ValidStmtNode> stmts;
	
	public ValidGroupStmtNode(SyntaxNode<?> syntax, FunctionState state, List<ValidStmtNode> stmts) {
		super(syntax, state);
		this.stmts = stmts;
	}
	
	@Override
	public String getName() {
		return "group_stmt";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, stmts.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	public ValidGroupStmtNode simplify() {
		return new ValidGroupStmtNode(getSyntax(), getState(), stmts.stream()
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
	
	@Override
	protected ReturnPossibilities calcReturnPossibilities() {
		return stmts.stream().map(ValidStmtNode::getReturnPossibilities)
				.reduce(ReturnPossibilities::followedBy).orElse(ReturnPossibilities.NONE);
	}
	
}
