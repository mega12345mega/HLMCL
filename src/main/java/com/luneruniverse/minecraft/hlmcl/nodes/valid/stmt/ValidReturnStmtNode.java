package com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt;

import com.luneruniverse.minecraft.hlmcl.ReturnPossibilities;
import com.luneruniverse.minecraft.hlmcl.ReturnType;
import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidReturnStmtNode extends ValidStmtNode {
	
	private final ReturnType type;
	private final ValidExprNode<?> value;
	
	public ValidReturnStmtNode(SyntaxNode<?> syntax, FunctionState state, ReturnType type, ValidExprNode<?> value) {
		switch (type) {
			case NONE -> throw new IllegalArgumentException("type cannot be NONE");
			case EXIT -> {
				if (value == null)
					throw new IllegalArgumentException("type EXIT requires value");
			}
			case RETURN -> {}
			case DONE, NEXT, REDO -> {
				if (value != null)
					throw new IllegalArgumentException("type " + type + " requires no value");
			}
		}
		
		super(syntax, state);
		this.type = type;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "return_stmt:" + type;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		if (value == null)
			return new Tree<>(this);
		return new Tree<>(this, value.toTree());
	}
	
	@Override
	public ValidReturnStmtNode simplify() {
		return new ValidReturnStmtNode(getSyntax(), getState(), type, value == null ? null : value.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		if (value != null) {
			value.compileTo(function);
			function.println("data modify storage hlmcl:data return_value set from storage hlmcl:data stack[-1]");
			function.printPopStack();
		}
		function.println("data modify storage hlmcl:data return_type set value " + type.ordinal());
		function.println("return 0");
	}
	
	@Override
	public boolean hasSideEffects() {
		// TODO allow loops with no actual side effects to be removed completely
		return true;
	}
	
	@Override
	protected ReturnPossibilities calcReturnPossibilities() {
		return ReturnPossibilities.ofGuaranteed(type);
	}
	
}
