package com.luneruniverse.minecraft.hlmcl.nodes.syntax.macro;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.ExprMacroType;
import com.luneruniverse.minecraft.hlmcl.nodes.referencemacrotype.ReferenceMacroType;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.macro.ValidExprReferenceMacroNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxExprReferenceMacroNode extends SyntaxMacroNode<ValidExprReferenceMacroNode> {
	
	private final ExprMacroType escapeType;
	private final ReferenceMacroType refType;
	private final SyntaxExprNode<?> expr;
	
	public SyntaxExprReferenceMacroNode(ParserRuleContext ctx, ExprMacroType escapeType, ReferenceMacroType refType, SyntaxExprNode<?> expr) {
		super(ctx);
		this.escapeType = escapeType;
		this.refType = refType;
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "expr_reference_macro:" + escapeType + ":" + refType;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	public ValidExprReferenceMacroNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> expr = this.expr.validate(problems, state);
		
		if (expr == null)
			return null;
		
		if (!refType.validate(problems, expr))
			return null;
		
		return new ValidExprReferenceMacroNode(this, state.get(), escapeType, refType, expr);
	}
	
}
