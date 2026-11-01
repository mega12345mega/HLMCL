package com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg.ValidMapValueSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg.ValidSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxMapValueSelectorArgNode extends SyntaxSelectorArgNode<ValidMapValueSelectorArgNode> {
	
	private final String name;
	private final List<SyntaxSelectorArgNode<?>> args;
	
	public SyntaxMapValueSelectorArgNode(ParserRuleContext ctx, String name, List<SyntaxSelectorArgNode<?>> args) {
		super(ctx);
		this.name = name;
		this.args = args;
	}
	
	@Override
	public String getName() {
		return "map_value_selector_arg:" + name;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, args.stream().map(SyntaxNode::toTree).toList());
	}
	
	@Override
	public ValidMapValueSelectorArgNode validate(ProblemList problems, Pointer<FunctionState> state) {
		boolean valid = true;
		List<ValidSelectorArgNode> args = new ArrayList<>();
		
		for (SyntaxSelectorArgNode<?> syntaxArg : this.args) {
			ValidSelectorArgNode arg = syntaxArg.validate(problems, state);
			args.add(arg);
			valid &= (arg != null);
		}
		
		if (!valid)
			return null;
		
		return new ValidMapValueSelectorArgNode(this, state.get(), name, args);
	}
	
}
