package com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement.SyntaxPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.ValidVariableSelectorNode;
import com.luneruniverse.minecraft.hlmcl.path.PathUtils;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxVariableSelectorNode extends SyntaxSelectorNode<ValidVariableSelectorNode> {
	
	private final String name;
	private final SyntaxExprNode<?> filter;
	private final SyntaxPathElementNode<?> path;
	
	public SyntaxVariableSelectorNode(ParserRuleContext ctx, String name, SyntaxExprNode<?> filter, SyntaxPathElementNode<?> path) {
		super(ctx);
		this.name = name;
		this.filter = filter;
		this.path = path;
	}
	
	@Override
	public String getName() {
		return "variable_selector:" + name;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		List<Tree<SyntaxNode<?>>> children = new ArrayList<>();
		if (filter != null)
			children.add(filter.toTree());
		if (path != null)
			children.add(path.toTree());
		return new Tree<>(this, children);
	}
	
	@Override
	public ValidVariableSelectorNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> filter = (this.filter == null ? null : this.filter.validate(problems, state));
		ValidPathElementNode<?> path = (this.path == null ? null : this.path.validate(problems, state));
		
		if (!state.get().getVariables().has(name)) {
			problems.addError(getCtx(), "Variable is not defined: " + name);
			return null;
		}
		
		if (this.filter != null && filter == null || this.path != null && path == null)
			return null;
		
		Type varType = state.get().getVariables().get(name).getType();
		if (!PathUtils.validate(problems, getCtx(), "variable '" + name + "'", varType, filter, path))
			return null;
		
		return new ValidVariableSelectorNode(this, state.get(), name, filter, path);
	}
	
}
