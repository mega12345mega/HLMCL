package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.PathInfo;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

import io.github.ensgijs.nbt.tag.StringTag;

public class ValidConstantPathExprNode extends ValidPathExprNode {
	
	private final List<? extends ValidSideEffectExprNode<?>> sideEffects;
	private final StringTag path;
	
	public ValidConstantPathExprNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state, List<? extends ValidSideEffectExprNode<?>> sideEffects, StringTag path) {
		super(syntax, state);
		this.sideEffects = sideEffects;
		this.path = path;
	}
	
	@Override
	public String getName() {
		return "constant_path_expr:" + Util.toSNBT(path);
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, sideEffects.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	protected ValidConstantPathExprNode simplifyNonConstant() {
		throw new AssertionError();
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		for (ValidSideEffectExprNode<?> sideEffect : sideEffects) {
			sideEffect.compileTo(function);
			function.printPopStack();
		}
		
		function.println("data modify storage hlmcl:data stack append value " + Util.toSNBT(path));
	}
	
	@Override
	public List<? extends ValidSideEffectExprNode<?>> getSideEffects() {
		return sideEffects;
	}
	
	@Override
	protected StringTag calcConstant(Pointer<LocalVarState> state) {
		return path;
	}
	
	@Override
	protected String calcConstantVarName(Pointer<LocalVarState> state) {
		return PathInfo.forAlreadyValidated(this).varName();
	}
	
}
