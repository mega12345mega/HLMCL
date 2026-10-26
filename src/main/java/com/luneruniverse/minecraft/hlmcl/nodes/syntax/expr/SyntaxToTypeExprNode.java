package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidToTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxToTypeExprNode extends SyntaxExprNode<ValidToTypeExprNode> {
	
	private final PrimitiveType type;
	private final SyntaxExprNode<?> expr;
	
	public SyntaxToTypeExprNode(ParserRuleContext ctx, PrimitiveType type, SyntaxExprNode<?> expr) {
		super(ctx);
		this.type = type;
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "to_type_expr:" + type.getTypeString();
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	public ValidToTypeExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> expr = this.expr.validate(problems, state);
		if (expr == null)
			return null;
		
		if (type == PrimitiveType.STRING)
			return new ValidToTypeExprNode(this, state.get(), type, expr);
		
		Type exprType = expr.getType();
		
		if (exprType.isAny()) {
			problems.addError(getCtx(), "Type of argument is unknown");
			return null;
		}
		
		PrimitiveType exprPrimitiveType = exprType.asPrimitive();
		
		if (type == exprPrimitiveType)
			return new ValidToTypeExprNode(this, state.get(), type, expr);
		
		if (type.isNumber() && exprPrimitiveType.isNumber())
			return new ValidToTypeExprNode(this, state.get(), type, expr);
		
		problems.addError(getCtx(), "Cannot convert type to '" + type.getTypeString() + "': " + exprPrimitiveType.getTypeString());
		return null;
	}
	
}
