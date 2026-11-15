package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.ValidSelectorNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidSelectorExprNode extends ValidExprNode<Tag> {
	
	private final ValidSelectorNode selector;
	
	public ValidSelectorExprNode(SyntaxNode<?> syntax, FunctionState state, ValidSelectorNode selector) {
		super(syntax, state);
		this.selector = selector;
	}
	
	@Override
	public String getName() {
		return "selector_expr";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, selector.toTree());
	}
	
	@Override
	protected ValidSelectorExprNode simplifyNonConstant() {
		return new ValidSelectorExprNode(getSyntax(), getState(), selector.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.println("data modify storage hlmcl:data stack append value " + selector.getDefaultEndValue());
		
		function.pushRawMacro();
		function.getMacro().append("data modify storage hlmcl:data ");
		function.getMacro().appendStackReference(-1);
		function.getMacro().append(" set from ");
		selector.compileTo(function);
		function.popMacro();
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return selector.getSideEffects();
	}
	
	@Override
	protected Type calcType() {
		return selector.getEndType();
	}
	
	@Override
	protected Tag calcConstant() {
		return selector.getValue();
	}
	
}
