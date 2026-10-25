package com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.ListFilterPathElement;
import com.luneruniverse.minecraft.hlmcl.path.PathTarget;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidListFilterPathElementNode extends ValidPathElementNode<ListFilterPathElement> {
	
	private final ValidExprNode<?> filter;
	
	public ValidListFilterPathElementNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> filter) {
		super(syntax, state);
		this.filter = filter;
	}
	
	@Override
	public String getName() {
		return "list_filter_path_element";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, filter.toTree());
	}
	
	@Override
	protected ValidListFilterPathElementNode simplifyNonConstant() {
		return new ValidListFilterPathElementNode(getSyntax(), getState(), filter.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.getMacro().append("[");
		function.getMacro().appendArg(filter);
		function.getMacro().append("]");
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return filter.getSideEffects();
	}
	
	@Override
	protected ListFilterPathElement calcConstant() {
		if (!filter.isConstant())
			return null;
		
		return new ListFilterPathElement(filter.getConstant().asCompoundTag());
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
		return false;
	}
	
	@Override
	public boolean requiresDot() {
		return false;
	}
	
}
