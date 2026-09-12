package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class ValidBlockStmtNode extends ValidStmtNode {
	
	private final ValidCodeNode code;
	
	public ValidBlockStmtNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state, ValidCodeNode code) {
		super(syntax, state);
		this.code = code;
	}
	
	@Override
	public String getName() {
		return "block_stmt";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, code.toTree());
	}
	
	@Override
	public ValidBlockStmtNode simplify() {
		return new ValidBlockStmtNode(getSyntax(), getState(), code.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		code.compileTo(function);
	}
	
	@Override
	public List<ValidStmtNode> getSideEffects() {
		return code.getSideEffects();
	}
	
}
