package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidPathExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidReferenceExprNode;
import com.luneruniverse.minecraft.hlmcl.path.PathInfo;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxReferenceExprNode extends SyntaxExprNode<ValidReferenceExprNode> {
	
	private final SyntaxPathExprNode path;
	
	public SyntaxReferenceExprNode(ParserRuleContext ctx, SyntaxPathExprNode path) {
		super(ctx);
		this.path = path;
	}
	
	@Override
	public String getName() {
		return "reference_expr";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, path.toTree());
	}
	
	@Override
	public ValidReferenceExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidPathExprNode path = this.path.validate(problems, state);
		if (path == null)
			return null;
		
		if (!PathInfo.validate(problems, path).valid())
			return null;
		
		return new ValidReferenceExprNode(this, state.get(), path);
	}
	
}
