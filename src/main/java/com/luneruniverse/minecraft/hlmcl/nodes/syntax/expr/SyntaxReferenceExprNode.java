package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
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
	public Tree toTree() {
		return Tree.builder("reference_expr")
				.attr("name", name)
				.build();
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
