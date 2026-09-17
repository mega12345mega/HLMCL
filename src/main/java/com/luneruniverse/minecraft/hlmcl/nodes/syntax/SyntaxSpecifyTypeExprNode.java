package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidSpecifyTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxSpecifyTypeExprNode extends SyntaxExprNode<ValidSpecifyTypeExprNode> {
	
	private final PrimitiveType type;
	private final SyntaxExprNode<?> expr;
	
	public SyntaxSpecifyTypeExprNode(ParserRuleContext ctx, PrimitiveType type, SyntaxExprNode<?> expr) {
		super(ctx);
		this.type = type;
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "specify_type_expr:" + type.getTypeString();
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	public ValidSpecifyTypeExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> expr = this.expr.validate(problems, state);
		if (expr == null)
			return null;
		
		Type exprType = expr.getType();
		if (!exprType.isSuperSetOf(type) && !type.isSuperSetOf(exprType)) {
			problems.addProblem(getCtx(), "Type of argument is incompatible with '" + type.getTypeString() + "': " + exprType.getTypeString());
			return null;
		}
		
		return new ValidSpecifyTypeExprNode(this, state, type, expr);
	}
	
}
