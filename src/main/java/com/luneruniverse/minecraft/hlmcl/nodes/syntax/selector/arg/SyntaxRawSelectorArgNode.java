package com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg.ValidRawSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class SyntaxRawSelectorArgNode extends SyntaxSelectorArgNode<ValidRawSelectorArgNode> {
	
	private final SyntaxExprNode<?> name;
	private final boolean not;
	private final SyntaxExprNode<?> value;
	
	public SyntaxRawSelectorArgNode(ParserRuleContext ctx, SyntaxExprNode<?> name, boolean not, SyntaxExprNode<?> value) {
		super(ctx);
		this.name = name;
		this.not = not;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "raw_selector_arg:" + (not ? "!=" : "=");
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		if (name == null)
			return new Tree<>(this, value.toTree());
		return new Tree<>(this, name.toTree(), value.toTree());
	}
	
	@Override
	public ValidRawSelectorArgNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> name = (this.name == null ? null : this.name.validate(problems, state));
		ValidExprNode<?> value = this.value.validate(problems, state);
		
		if (this.name != null && name == null)
			return null;
		
		if (name != null && (name.getType().isAny() || name.getType().asPrimitive() != PrimitiveType.STRING)) {
			problems.addError(this.name.getCtx(), "Not a string: " + name.getType().getTypeString());
			return null;
		}
		
		if (value == null)
			return null;
		
		if (name == null && (value.getType().isAny() || value.getType().asPrimitive() != PrimitiveType.STRING)) {
			problems.addError(this.value.getCtx(), "Not a string: " + value.getType().getTypeString());
			return null;
		}
		
		return new ValidRawSelectorArgNode(this, state.get(), name, not, value);
	}
	
}
