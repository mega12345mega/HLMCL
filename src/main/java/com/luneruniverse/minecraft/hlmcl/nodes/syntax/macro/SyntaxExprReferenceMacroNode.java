package com.luneruniverse.minecraft.hlmcl.nodes.syntax.macro;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.ExprMacroType;
import com.luneruniverse.minecraft.hlmcl.nodes.referencemacrotype.ReferenceMacroType;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.macro.ValidExprMacroNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.macro.ValidExprUnresolvedReferenceMacroNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.macro.ValidMacroNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxExprReferenceMacroNode extends SyntaxMacroNode<ValidMacroNode> {
	
	private final boolean resolved;
	private final ExprMacroType escapeType;
	private final ReferenceMacroType refType;
	private final SyntaxExprNode<?> expr;
	
	public SyntaxExprReferenceMacroNode(ParserRuleContext ctx, boolean inCommand, ExprMacroType escapeType, ReferenceMacroType refType, SyntaxExprNode<?> expr) {
		super(ctx);
		this.resolved = !(inCommand && escapeType == ExprMacroType.RAW);
		this.escapeType = escapeType;
		this.refType = refType;
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "expr_reference_macro:" + (resolved ? "resolved:" : "unresolved:") + escapeType + ":" + refType;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	public ValidMacroNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> expr = this.expr.validate(problems, state);
		
		if (expr == null)
			return null;
		
		if (!refType.validate(problems, expr))
			return null;
		
		if (resolved)
			return new ValidExprMacroNode(this, state.get(), escapeType, refType.resolved(this, state.get(), expr));
		return new ValidExprUnresolvedReferenceMacroNode(this, state.get(), escapeType, refType, expr);
	}
	
}
