package com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement;

import java.util.List;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.CompoundKeyPathElement;
import com.luneruniverse.minecraft.hlmcl.path.PathTarget;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidCompoundKeyPathElementNode extends ValidPathElementNode<CompoundKeyPathElement> {
	
	private final ValidExprNode<?> key;
	private final ValidExprNode<?> filter;
	private final boolean inlineConstants;
	
	private ValidCompoundKeyPathElementNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> key, ValidExprNode<?> filter, boolean inlineConstants) {
		super(syntax, state);
		this.key = key;
		this.filter = filter;
		this.inlineConstants = inlineConstants;
	}
	public ValidCompoundKeyPathElementNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> key, ValidExprNode<?> filter) {
		this(syntax, state, key, filter, false);
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + "compound_key_path_element";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		if (filter == null)
			return new Tree<>(this, key.toTree());
		return new Tree<>(this, key.toTree(), filter.toTree());
	}
	
	@Override
	protected ValidCompoundKeyPathElementNode simplifyNonConstant() {
		return new ValidCompoundKeyPathElementNode(getSyntax(), getState(),
				key.simplify(), (filter == null ? null : filter.simplify()), true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.getMacro().appendEscapedStringArg(key, inlineConstants);
		
		if (filter != null)
			function.getMacro().appendArg(filter, inlineConstants);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		if (filter == null)
			return key.getSideEffects();
		return Stream.concat(key.getSideEffects().stream(), filter.getSideEffects().stream()).toList();
	}
	
	@Override
	protected CompoundKeyPathElement calcConstant() {
		if (!(key.isConstant() && (filter == null || filter.isConstant())))
			return null;
		
		String keyConstant = key.getConstant().asStringTag().getValue();
		if (filter == null)
			return new CompoundKeyPathElement(keyConstant);
		return new CompoundKeyPathElement(keyConstant, filter.getConstant().asCompoundTag());
	}
	
	@Override
	public PathTarget getTarget() {
		return PathTarget.COMPOUND;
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
		return true;
	}
	
}
