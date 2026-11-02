package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.Collections;
import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidReferenceExprNode extends ValidExprNode<Tag> {
	
	private final String name;
	
	public ValidReferenceExprNode(SyntaxNode<?> syntax, FunctionState state, String name) {
		super(syntax, state);
		this.name = name;
	}
	
	@Override
	public String getName() {
		return "reference_expr:" + name;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this);
	}
	
	@Override
	protected ValidReferenceExprNode simplifyNonConstant() {
		return this;
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.println("data modify storage hlmcl:data stack append from storage hlmcl:data " + getState().getVariables().get(name).getPath());
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return Collections.emptyList();
	}
	
	@Override
	protected Type calcType() {
		return getState().getVariables().get(name).getType();
	}
	
	@Override
	protected Tag calcConstant() {
		return getState().getVariables().getValue(name);
	}
	
}
