package com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.SelectorArgValueType;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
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
	public String getName() {
		return "range_value_selector_arg:" + (min == null ? "max" : (max == null ? "min" : "bounded"));
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		if (min == null)
			return new Tree<>(this, max.toTree());
		if (max == null)
			return new Tree<>(this, min.toTree());
		return new Tree<>(this, min.toTree(), max.toTree());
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
