package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg.SyntaxSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidEntitySelectorStringExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg.ValidSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxEntitySelectorStringExprNode extends SyntaxExprNode<ValidEntitySelectorStringExprNode> {
	
	private final String selector;
	private final List<SyntaxSelectorArgNode<?>> args;
	
	public SyntaxEntitySelectorStringExprNode(ParserRuleContext ctx, String selector, List<SyntaxSelectorArgNode<?>> args) {
		super(ctx);
		this.selector = selector;
		this.args = args;
	}
	
	@Override
	public String getName() {
		return "entity_selector_string_expr:" + selector;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, args.stream().map(SyntaxNode::toTree).toList());
	}
	
	@Override
	public ValidEntitySelectorStringExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		boolean valid = true;
		List<ValidSelectorArgNode> args = new ArrayList<>();
		
		for (SyntaxSelectorArgNode<?> syntaxArg : this.args) {
			ValidSelectorArgNode arg = syntaxArg.validate(problems, state);
			args.add(arg);
			valid &= (arg != null);
		}
		
		if (!valid)
			return null;
		
		return new ValidEntitySelectorStringExprNode(this, state.get(), selector, args);
		
		// TODO require limit=1 for /data
	}
	
}
