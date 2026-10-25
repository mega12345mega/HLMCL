package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidReferenceExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxReferenceExprNode extends SyntaxExprNode<ValidReferenceExprNode> {
	
	private final String name;
	
	public SyntaxReferenceExprNode(ParserRuleContext ctx, String name) {
		super(ctx);
		this.name = name;
	}
	
	@Override
	public String getName() {
		return "reference_expr:" + name;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this);
	}
	
	@Override
	public ValidReferenceExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		if (!state.get().getVariables().has(name)) {
			problems.addError(getCtx(), "Variable is not defined: " + name);
			return null;
		}
		
		return new ValidReferenceExprNode(this, state.get(), name);
	}
	
}
