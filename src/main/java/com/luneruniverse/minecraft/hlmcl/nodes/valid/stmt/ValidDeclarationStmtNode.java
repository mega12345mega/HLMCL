package com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt;

import com.luneruniverse.minecraft.hlmcl.ReturnPossibilities;
import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidDeclarationStmtNode extends ValidStmtNode {
	
	private final Type type;
	private final String name;
	private final ValidExprNode<?> value;
	
	public ValidDeclarationStmtNode(SyntaxNode<?> syntax, FunctionState state, Type type, String name, ValidExprNode<?> value) {
		super(syntax, state);
		this.type = type;
		this.name = name;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "declaration_stmt:" + type.getTypeString() + ":" + name;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, value.toTree());
	}
	
	@Override
	public ValidDeclarationStmtNode simplify() {
		return new ValidDeclarationStmtNode(getSyntax(), getState(), type, name, value.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		value.compileTo(function);
		function.println("data modify storage hlmcl:data localvars." + name + " set from storage hlmcl:data stack[-1]");
		function.printPopStack();
	}
	
	@Override
	public boolean hasSideEffects() {
		return true;
	}
	
	@Override
	protected ReturnPossibilities calcReturnPossibilities() {
		return ReturnPossibilities.NONE;
	}
	
}
