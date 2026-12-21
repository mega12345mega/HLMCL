package com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.SelectorArgValueType;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg.ValidSingleValueSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxSingleValueSelectorArgNode extends SyntaxSelectorArgNode<ValidSingleValueSelectorArgNode> {
	
	private final String name;
	private final boolean not;
	private final SyntaxExprNode<?> value;
	
	public SyntaxSingleValueSelectorArgNode(ParserRuleContext ctx, String name, boolean not, SyntaxExprNode<?> value) {
		super(ctx);
		this.name = name;
		this.not = not;
		this.value = value;
	}
	
	@Override
	public Tree toTree() {
		return Tree.builder("single_value_selector_arg")
				.attr("name", name)
				.attr("comparator", not ? "!=" : "=")
				.child("value", value)
				.build();
	}
	
	@Override
	public ValidSingleValueSelectorArgNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> value = (this.value == null ? null : this.value.validate(problems, state));
		
		if (this.value != null && value == null)
			return null;
		
		if (value != null) {
			if (!SelectorArgValueType.validate(problems, name, value))
				return null;
		}
		
		return new ValidSingleValueSelectorArgNode(this, state.get(), name, not, value);
	}
	
}
