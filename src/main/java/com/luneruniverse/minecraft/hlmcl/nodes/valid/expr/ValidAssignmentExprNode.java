package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.ValidSelectorNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidAssignmentExprNode extends ValidSideEffectExprNode<Tag> {
	
	private final ValidSelectorNode selector;
	private final ValidExprNode<?> value;
	
	public ValidAssignmentExprNode(SyntaxNode<?> syntax, FunctionState state, ValidSelectorNode selector, ValidExprNode<?> value) {
		super(syntax, state);
		this.selector = selector;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "assignment_expr";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, selector.toTree(), value.toTree());
	}
	
	@Override
	protected ValidAssignmentExprNode simplifyNonConstant() {
		return new ValidAssignmentExprNode(getSyntax(), getState(), selector.simplify(), value.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		value.compileTo(function);
		
		function.pushRawMacro();
		function.getMacro().append("data modify ");
		selector.compileTo(function);
		function.getMacro().append(" set from storage hlmcl:data ");
		function.getMacro().appendStackReference(-1);
		function.popMacro();
	}
	
	@Override
	protected Type calcType() {
		return value.getType();
	}
	
	@Override
	protected Tag calcConstant() {
		return value.getConstantOrNull();
	}
	
}
