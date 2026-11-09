package com.luneruniverse.minecraft.hlmcl.nodes.syntax.macro;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nodes.ExprMacroType;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.macro.ValidExprMacroNode;
import com.luneruniverse.minecraft.hlmcl.output.QuoteType;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxExprMacroNode extends SyntaxMacroNode<ValidExprMacroNode> {
	
	private final ExprMacroType type;
	private final SyntaxExprNode<?> expr;
	
	public SyntaxExprMacroNode(ParserRuleContext ctx, ExprMacroType type, SyntaxExprNode<?> expr) {
		super(ctx);
		this.type = type;
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "expr_macro_node:" + type;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	public ValidExprMacroNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> expr = this.expr.validate(problems, state);
		
		if (expr == null)
			return null;
		
		if (type == ExprMacroType.UNSAFE_RAW && expr.isConstant()) {
			String constant = Util.toMacroString(expr.getConstant());
			boolean singleQuoted = state.get().isStringSingleQuoted();
			if (!StringTag.escape(constant, singleQuoted ? QuoteType.SINGLE : QuoteType.DOUBLE).equals(constant)) {
				String quoteType = (singleQuoted ? "single-quoted" : "double-quoted");
				problems.addError(this.expr.getCtx(), "Unsafe raw macros within " + quoteType + " string literals must not contain characters that need escaping during " + quoteType + " concatentation, but this does: " + constant);
				return null;
			}
		}
		
		return new ValidExprMacroNode(this, state.get(), type, expr);
	}
	
}
