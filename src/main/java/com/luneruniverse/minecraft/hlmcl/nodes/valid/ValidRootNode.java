package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.Collections;
import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class ValidRootNode extends ValidNode {
	
	private final ValidCodeNode code;
	
	public ValidRootNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state, ValidCodeNode code) {
		super(syntax, state);
		this.code = code;
	}
	
	@Override
	public String getName() {
		return "root";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, code.toTree());
	}
	
	@Override
	public ValidRootNode simplify() {
		return new ValidRootNode(getSyntax(), getState(), code.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		code.compileTo(function);
	}
	
	@Override
	public List<ValidRootNode> getSideEffects() {
		return code.getSideEffects().isEmpty() ? Collections.emptyList() : List.of(this);
	}
	
}
