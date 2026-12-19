package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement.SyntaxPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidPathExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.path.PathUtils;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxPathExprNode extends SyntaxExprNode<ValidPathExprNode> {
	
	private final SyntaxExprNode<?> expr;
	private final SyntaxExprNode<?> filter;
	private final SyntaxPathElementNode<?> path;
	private final boolean collectAll;
	
	public SyntaxPathExprNode(ParserRuleContext ctx, SyntaxExprNode<?> expr, SyntaxExprNode<?> filter, SyntaxPathElementNode<?> path, boolean collectAll) {
		if (filter == null && path == null)
			throw new IllegalArgumentException("Must have a filter or path");
		
		super(ctx);
		this.expr = expr;
		this.filter = filter;
		this.path = path;
		this.collectAll = collectAll;
	}
	
	@Override
	public String getName() {
		return "path_expr:" + (collectAll ? "all" : "last");
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		if (filter == null)
			return new Tree<>(this, expr.toTree(), path.toTree());
		if (path == null)
			return new Tree<>(this, expr.toTree(), filter.toTree());
		return new Tree<>(this, expr.toTree(), filter.toTree(), path.toTree());
	}
	
	@Override
	public ValidPathExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> expr = this.expr.validate(problems, state);
		ValidExprNode<?> filter = (this.filter == null ? null : this.filter.validate(problems, state));
		ValidPathElementNode<?> path = (this.path == null ? null : this.path.validate(problems, state));
		
		if (expr == null || this.filter != null && filter == null || this.path != null && path == null)
			return null;
		
		if (!PathUtils.validate(problems, getCtx(), "root", expr.getType(), filter, path))
			return null;
		
		return new ValidPathExprNode(this, state.get(), expr, filter, path, collectAll);
	}
	
}
