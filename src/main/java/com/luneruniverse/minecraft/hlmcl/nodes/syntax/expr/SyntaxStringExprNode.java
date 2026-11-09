package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.macro.SyntaxMacroNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidStringExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.macro.ValidMacroNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.BranchType;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxStringExprNode extends SyntaxExprNode<ValidStringExprNode> {
	
	private final boolean singleQuoted;
	private final SyntaxMacroNode<?> macro;
	
	public SyntaxStringExprNode(ParserRuleContext ctx, boolean singleQuoted, SyntaxMacroNode<?> macro) {
		super(ctx);
		this.singleQuoted = singleQuoted;
		this.macro = macro;
	}
	
	@Override
	public String getName() {
		return "string_expr:" + (singleQuoted ? "single_quoted" : "double_quoted");
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, macro.toTree());
	}
	
	@Override
	public ValidStringExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		Pointer<FunctionState> macroState = state.copy();
		macroState.update(function -> function.setStringQuoteType(singleQuoted));
		ValidMacroNode macro = this.macro.validate(problems, macroState);
		
		if (macro == null)
			return null;
		
		state.merge(macroState, BranchType.WILL_EXECUTE);
		
		return new ValidStringExprNode(this, state.get(), singleQuoted, macro);
	}
	
}
