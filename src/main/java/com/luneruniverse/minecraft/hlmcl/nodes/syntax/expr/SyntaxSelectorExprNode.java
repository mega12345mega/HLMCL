package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.SyntaxSelectorNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSelectorExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.ValidSelectorNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxSelectorExprNode extends SyntaxExprNode<ValidSelectorExprNode> {
	
	private final SyntaxSelectorNode<?> selector;
	private final boolean collectAll;
	
	public SyntaxSelectorExprNode(ParserRuleContext ctx, SyntaxSelectorNode<?> selector, boolean collectAll) {
		super(ctx);
		this.selector = selector;
		this.collectAll = collectAll;
	}
	
	@Override
	public Tree toTree() {
		return Tree.builder("selector_expr")
				.attr("collect", collectAll ? "all" : "last")
				.child("selector", selector)
				.build();
	}
	
	@Override
	public ValidSelectorExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidSelectorNode selector = this.selector.validate(problems, state);
		if (selector == null)
			return null;
		
		return new ValidSelectorExprNode(this, state.get(), selector, collectAll);
	}
	
}
