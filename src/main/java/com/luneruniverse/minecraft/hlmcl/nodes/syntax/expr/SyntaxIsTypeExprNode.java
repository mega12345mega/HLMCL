package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidIsTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class SyntaxIsTypeExprNode extends SyntaxExprNode<ValidIsTypeExprNode> {
	
	private final PrimitiveType type;
	private final SyntaxExprNode<?> expr;
	
	public SyntaxIsTypeExprNode(ParserRuleContext ctx, PrimitiveType type, SyntaxExprNode<?> expr) {
		super(ctx);
		this.type = type;
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "is_type_expr:" + type.getTypeString();
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	public ValidIsTypeExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> expr = this.expr.validate(problems, state);
		if (expr == null)
			return null;
		
		if (!type.isRelatedTo(expr.getType())) {
			problems.addError(getCtx(), "Type of argument is unrelated to '" + type.getTypeString() + "': " + expr.getType().getTypeString());
			return null;
		}
		
		return new ValidIsTypeExprNode(this, state.get(), type, expr);
	}
	
}
