package com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.SelectorArgValueType;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg.ValidRangeValueSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxRangeValueSelectorArgNode extends SyntaxSelectorArgNode<ValidRangeValueSelectorArgNode> {
	
	private final String name;
	private final SyntaxExprNode<?> min;
	private final SyntaxExprNode<?> max;
	
	public SyntaxRangeValueSelectorArgNode(ParserRuleContext ctx, String name, SyntaxExprNode<?> min, SyntaxExprNode<?> max) {
		super(ctx);
		this.name = name;
		this.min = min;
		this.max = max;
	}
	
	@Override
	public Tree toTree() {
		return Tree.builder("range_value_selector_arg")
				.attr("name", name)
				.child("min", min)
				.child("max", max)
				.build();
	}
	
	@Override
	public ValidRangeValueSelectorArgNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> min = (this.min == null ? null : this.min.validate(problems, state));
		ValidExprNode<?> max = (this.max == null ? null : this.max.validate(problems, state));
		
		boolean valid = true;
		
		if (min != null) {
			if (!SelectorArgValueType.validate(problems, name, min))
				valid = false;
		}
		
		if (max != null) {
			if (!SelectorArgValueType.validate(problems, name, max))
				valid = false;
		}
		
		if (!valid || this.min != null && min == null || this.max != null && max == null)
			return null;
		
		return new ValidRangeValueSelectorArgNode(this, state.get(), name, min, max);
	}
	
}
