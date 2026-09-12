package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class ValidCodeNode extends ValidNode {
	
	private final List<ValidStmtNode> stmts;
	
	public ValidCodeNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state, List<ValidStmtNode> stmts) {
		super(syntax, state);
		this.stmts = stmts;
	}
	
	@Override
	public String getName() {
		return "code";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, stmts.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	public ValidCodeNode simplify() {
		return new ValidCodeNode(getSyntax(), getState(), stmts.stream()
				.filter(stmt -> !stmt.getSideEffects().isEmpty()).map(ValidStmtNode::simplify).toList());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		for (ValidStmtNode stmt : stmts)
			stmt.compileTo(function);
	}
	
	@Override
	public List<ValidStmtNode> getSideEffects() {
		return stmts.stream().filter(stmt -> !stmt.getSideEffects().isEmpty()).toList();
	}
	
}
