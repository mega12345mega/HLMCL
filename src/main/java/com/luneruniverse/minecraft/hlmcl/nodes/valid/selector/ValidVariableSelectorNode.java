package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.PathElement;
import com.luneruniverse.minecraft.hlmcl.path.PathUtils;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidVariableSelectorNode extends ValidSelectorNode {
	
	private final String name;
	private final ValidExprNode<?> filter;
	private final ValidPathElementNode<?> path;
	private final boolean inlineConstants;
	
	private ValidVariableSelectorNode(SyntaxNode<?> syntax, FunctionState state, String name, ValidExprNode<?> filter, ValidPathElementNode<?> path, boolean inlineConstants) {
		super(syntax, state);
		this.name = name;
		this.filter = filter;
		this.path = path;
		this.inlineConstants = inlineConstants;
	}
	public ValidVariableSelectorNode(SyntaxNode<?> syntax, FunctionState state, String name, ValidExprNode<?> filter, ValidPathElementNode<?> path) {
		this(syntax, state, name, filter, path, false);
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + "variable_selector:" + name;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		List<Tree<ValidNode>> children = new ArrayList<>();
		if (filter != null)
			children.add(filter.toTree());
		if (path != null)
			children.add(path.toTree());
		return new Tree<>(this, children);
	}
	
	@Override
	public ValidVariableSelectorNode simplify() {
		return new ValidVariableSelectorNode(getSyntax(), getState(), name, filter == null ? null : filter.simplify(), path == null ? null : path.simplify(), true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.getMacro().append("storage hlmcl:data ");
		function.getMacro().append(getState().getVariables().get(name).getPath());
		if (filter != null)
			function.getMacro().appendArg(filter, inlineConstants);
		if (path != null) {
			if (path.requiresDot())
				function.getMacro().append(".");
			path.compileTo(function);
		}
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		List<ValidSideEffectExprNode<?>> output = new ArrayList<>();
		if (filter != null)
			output.addAll(filter.getSideEffects());
		if (path != null)
			output.addAll(path.getSideEffects());
		return output;
	}
	
	@Override
	public boolean rootBugApplies() {
		return false;
	}
	
	@Override
	public Type getEndType() {
		return PathUtils.getEndType(getState().getVariables().get(name).getType(), filter, path);
	}
	
	@Override
	public Tag getDefaultEndValue() {
		return PathUtils.getDefaultEndValue(getState().getVariables().get(name).getType(), filter, path);
	}
	
	@Override
	public Tag getValue() {
		if (!(getState().getVariables().hasValue(name) && (filter == null || filter.isConstant()) && (path == null || path.isConstant())))
			return null;
		
		Type varType = getState().getVariables().get(name).getType();
		Tag varValue = getState().getVariables().getValue(name);
		
		if (filter != null) {
			if (!(varValue instanceof CompoundTag compoundTag && PathElement.matches(filter.getConstant().asCompoundTag(), compoundTag)))
				return PathUtils.getDefaultEndValue(varType, filter, path);
		}
		
		if (path == null)
			return varValue;
		
		Optional<Tag> output = path.getConstant().get(varValue).reduce((a, b) -> b);
		if (output.isPresent())
			return output.get();
		
		return PathUtils.getDefaultEndValue(varType, filter, path);
	}
	
	@Override
	public void setValue(Pointer<FunctionState> state, Tag value) {
		Tag varValue;
		if ((filter == null || filter.isConstant()) && (path == null || path.isConstant()) && value != null) {
			if (filter == null && path == null) {
				varValue = value;
			} else if (state.get().getVariables().hasValue(name)) {
				Tag prevValue = state.get().getVariables().getValue(name);
				if (filter != null && !(prevValue instanceof CompoundTag compoundTag && PathElement.matches(filter.getConstant().asCompoundTag(), compoundTag))) {
					varValue = prevValue;
				} else {
					if (path == null) {
						varValue = value;
					} else {
						varValue = prevValue.copy();
						path.getConstant().set(varValue, value);
					}
				}
			} else {
				varValue = null;
			}
		} else {
			varValue = null;
		}
		
		state.update(FunctionState::updateVariables, variables -> variables.setValue(name, varValue));
	}
	
}
