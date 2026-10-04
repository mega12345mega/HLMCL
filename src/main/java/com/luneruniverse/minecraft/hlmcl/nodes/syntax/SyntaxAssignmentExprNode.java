package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidAssignmentExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.path.PathElement;
import com.luneruniverse.minecraft.hlmcl.path.PathUtils;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxAssignmentExprNode extends SyntaxExprNode<ValidAssignmentExprNode> {
	
	private final String name;
	private final SyntaxExprNode<?> filter;
	private final SyntaxPathElementNode<?> path;
	private final SyntaxExprNode<?> value;
	
	public SyntaxAssignmentExprNode(ParserRuleContext ctx, String name, SyntaxExprNode<?> filter, SyntaxPathElementNode<?> path, SyntaxExprNode<?> value) {
		super(ctx);
		this.name = name;
		this.filter = filter;
		this.path = path;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "assignment_expr:" + name;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		List<Tree<SyntaxNode<?>>> children = new ArrayList<>();
		if (filter != null)
			children.add(filter.toTree());
		if (path != null)
			children.add(path.toTree());
		children.add(value.toTree());
		return new Tree<>(this, children);
	}
	
	@Override
	public ValidAssignmentExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> value = this.value.validate(problems, state);
		ValidExprNode<?> filter = (this.filter == null ? null : this.filter.validate(problems, state));
		ValidPathElementNode<?> path = (this.path == null ? null : this.path.validate(problems, state));
		
		if (!state.get().getVariables().has(name)) {
			problems.addProblem(getCtx(), "Variable is not defined: " + name);
			return null;
		}
		
		if (this.filter != null && filter == null || this.path != null && path == null)
			return null;
		
		Type varType = state.get().getVariables().get(name).getType();
		
		if (!PathUtils.validate(problems, getCtx(), "variable '" + name + "'", varType, filter, path))
			return null;
		
		if (value == null)
			return null;
		
		Type endType = PathUtils.getEndType(varType, filter, path);
		Type valueType = value.getType();
		if (!endType.isSuperSetOf(valueType)) {
			problems.addProblem(this.value.getCtx(), "Doesn't fit into type '" + endType.getTypeString() + "': " + valueType.getTypeString());
			return null;
		}
		
		Tag knownValue;
		if ((filter == null || filter.isConstant()) && (path == null || path.isConstant()) && value.isConstant()) {
			if (filter == null && path == null) {
				knownValue = value.getConstant();
			} else if (state.get().getVariables().hasValue(name)) {
				Tag prevValue = state.get().getVariables().getValue(name);
				if (filter != null && !(prevValue instanceof CompoundTag compoundTag && PathElement.matches(filter.getConstant().asCompoundTag(), compoundTag))) {
					knownValue = prevValue;
				} else {
					if (path == null) {
						knownValue = value.getConstant();
					} else {
						knownValue = prevValue.copy();
						path.getConstant().set(knownValue, value.getConstant());
					}
				}
			} else {
				knownValue = null;
			}
		} else {
			knownValue = null;
		}
		state.update(FunctionState::updateVariables, variables -> variables.setValue(name, knownValue));
		
		return new ValidAssignmentExprNode(this, state.get(), name, filter, path, value);
	}
	
}
