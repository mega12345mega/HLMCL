package com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.PathTarget;
import com.luneruniverse.minecraft.hlmcl.path.RootFilterPathElement;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidRootFilterPathElementNode extends ValidPathElementNode<RootFilterPathElement> {
	
	private final ValidExprNode<?> filter;
	private final boolean inlineConstants;
	
	private ValidRootFilterPathElementNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> filter, boolean inlineConstants) {
		super(syntax, state);
		this.filter = filter;
		this.inlineConstants = inlineConstants;
	}
	public ValidRootFilterPathElementNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> filter) {
		this(syntax, state, filter, false);
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + "root_filter_path_element";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, filter.toTree());
	}
	
	@Override
	protected ValidRootFilterPathElementNode simplifyNonConstant() {
		return new ValidRootFilterPathElementNode(getSyntax(), getState(), filter.simplify(), true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.getMacro().appendArg(filter, inlineConstants);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return filter.getSideEffects();
	}
	
	@Override
	protected RootFilterPathElement calcConstant() {
		if (!filter.isConstant())
			return null;
		
		return new RootFilterPathElement(filter.getConstant().asCompoundTag());
	}
	
	@Override
	public PathTarget getTarget() {
		return PathTarget.COMPOUND;
	}
	
	@Override
	public boolean isRootFilter() {
		return true;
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
