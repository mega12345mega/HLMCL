package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class ValidRootNode extends ValidNode {
	
	private final ValidCodeNode code;
	
	public ValidRootNode(SyntaxNode<?> syntax, Pointer<FunctionState> state, ValidCodeNode code) {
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
		FunctionOutput codeFunction = function.getBundle().newHelper();
		code.compileTo(codeFunction);
		
		function.printInternalFunction("entrypoint_setup");
		function.printHelperFunction(codeFunction);
		function.printInternalFunction("entrypoint_cleanup");
	}
	
	@Override
	public boolean hasSideEffects() {
		return code.hasSideEffects();
	}
	
}
