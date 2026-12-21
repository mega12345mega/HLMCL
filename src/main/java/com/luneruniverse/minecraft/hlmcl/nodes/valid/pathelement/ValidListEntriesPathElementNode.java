package com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement;

import java.util.Collections;
import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.ListEntriesPathElement;
import com.luneruniverse.minecraft.hlmcl.path.PathTarget;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidListEntriesPathElementNode extends ValidPathElementNode<ListEntriesPathElement> {
	
	public ValidListEntriesPathElementNode(SyntaxNode<?> syntax, FunctionState state) {
		super(syntax, state);
	}
	
	@Override
	public Tree toTree() {
		return Tree.builder("list_entries_path_element").build();
	}
	
	@Override
	protected ValidListEntriesPathElementNode simplifyNonConstant() {
		throw new AssertionError();
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.getMacro().append("[]");
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return Collections.emptyList();
	}
	
	@Override
	protected ListEntriesPathElement calcConstant() {
		return new ListEntriesPathElement();
	}
	
	@Override
	public PathTarget getTarget() {
		return PathTarget.LIST;
	}
	
	@Override
	public boolean isRootFilter() {
		return false;
	}
	
	@Override
	public boolean isValidArrayPath() {
		return true;
	}
	
	@Override
	public boolean requiresDot() {
		return false;
	}
	
}
