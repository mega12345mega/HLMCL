package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg.SyntaxSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidTargetSelectorExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg.ValidSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxTargetSelectorExprNode extends SyntaxExprNode<ValidTargetSelectorExprNode> {
	
	private final String variable;
	private final List<SyntaxSelectorArgNode<?>> args;
	
	public SyntaxTargetSelectorExprNode(ParserRuleContext ctx, String variable, List<SyntaxSelectorArgNode<?>> args) {
		super(ctx);
		this.variable = variable;
		this.args = args;
	}
	
	@Override
	public Tree toTree() {
		return Tree.builder("target_selector_expr")
				.attr("variable", variable)
				.children("arg", args)
				.build();
	}
	
	@Override
	public ValidTargetSelectorExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		boolean valid = true;
		List<ValidSelectorArgNode> args = new ArrayList<>();
		
		for (SyntaxSelectorArgNode<?> syntaxArg : this.args) {
			ValidSelectorArgNode arg = syntaxArg.validate(problems, state);
			args.add(arg);
			valid &= (arg != null);
		}
		
		if (!valid)
			return null;
		
		return new ValidTargetSelectorExprNode(this, state.get(), variable, args);
	}
	
}
