package com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.ListIndexPathElement;
import com.luneruniverse.minecraft.hlmcl.path.PathTarget;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidListIndexPathElementNode extends ValidPathElementNode<ListIndexPathElement> {
	
	private final ValidExprNode<?> index;
	
	public ValidListIndexPathElementNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> index) {
		super(syntax, state);
		this.index = index;
	}
	
	@Override
	public String getName() {
		return "list_index_path_element";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, index.toTree());
	}
	
	@Override
	protected ValidListIndexPathElementNode simplifyNonConstant() {
		return new ValidListIndexPathElementNode(getSyntax(), getState(), index.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.getMacro().append("[");
		function.getMacro().appendArg(index);
		function.getMacro().append("]");
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return index.getSideEffects();
	}
	
	@Override
	protected ListIndexPathElement calcConstant() {
		if (!index.isConstant())
			return null;
		
		return new ListIndexPathElement(index.getConstant().asNumberTag().asInt());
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
