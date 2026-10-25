package com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidRootFilterPathElementNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxRootFilterPathElementNode extends SyntaxPathElementNode<ValidRootFilterPathElementNode> {
	
	private final SyntaxExprNode<?> filter;
	
	public SyntaxRootFilterPathElementNode(ParserRuleContext ctx, SyntaxExprNode<?> filter) {
		super(ctx);
		this.filter = filter;
	}
	
	@Override
	public String getName() {
		return "root_filter_path_element";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, filter.toTree());
	}
	
	@Override
	public ValidRootFilterPathElementNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> filter = this.filter.validate(problems, state);
		if (filter == null)
			return null;
		
		return new ValidRootFilterPathElementNode(this, state.get(), filter);
	}
	
}
