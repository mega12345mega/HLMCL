package com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg.ValidScoreSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class SyntaxScoreSelectorArgNode extends SyntaxSelectorArgNode<ValidScoreSelectorArgNode> {
	
	private final SyntaxExprNode<?> name;
	private final SyntaxExprNode<?> min;
	private final boolean range;
	private final SyntaxExprNode<?> max;
	
	public SyntaxScoreSelectorArgNode(ParserRuleContext ctx, SyntaxExprNode<?> name,
			SyntaxExprNode<?> min, boolean range, SyntaxExprNode<?> max) {
		super(ctx);
		this.name = name;
		this.min = min;
		this.range = range;
		this.max = max;
	}
	
	@Override
	public String getName() {
		return "score_selector_arg:" + (range ? (min == null ? "max" : (max == null ? "min" : "bounded")) : "exact");
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		List<Tree<SyntaxNode<?>>> children = new ArrayList<>();
		children.add(name.toTree());
		if (min != null)
			children.add(min.toTree());
		if (max != null)
			children.add(max.toTree());
		return new Tree<>(this, children);
	}
	
	@Override
	public ValidScoreSelectorArgNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> name = this.name.validate(problems, state);
		ValidExprNode<?> min = (this.min == null ? null : this.min.validate(problems, state));
		ValidExprNode<?> max = (this.max == null ? null : this.max.validate(problems, state));
		
		boolean valid = true;
		
		if (name != null) {
			if (name.getType().isAny() || name.getType().asPrimitive() != PrimitiveType.STRING) {
				problems.addError(this.name.getCtx(), "Not a string: " + name.getType().getTypeString());
				valid = false;
			}
			
			if (name.isConstant()) {
				String constant = name.getConstant().asStringTag().getValue();
				if (StringTag.isQuoteRequired(constant)) {
					problems.addError(this.name.getCtx(), "Scoreboard objectives must be an unquoted string, but this requires quotes: " + constant);
					valid = false;
				}
			}
		}
		
		if (min != null) {
			if (min.getType().isAny() || !min.getType().asPrimitive().isLikeInt()) {
				problems.addError(this.min.getCtx(), "Not an int-like type: " + min.getType().getTypeString());
				valid = false;
			}
		}
		
		if (max != null) {
			if (max.getType().isAny() || !max.getType().asPrimitive().isLikeInt()) {
				problems.addError(this.max.getCtx(), "Not an int-like type: " + max.getType().getTypeString());
				valid = false;
			}
		}
		
		if (!valid || name == null || this.min != null && min == null || this.max != null && max == null)
			return null;
		
		return new ValidScoreSelectorArgNode(this, state.get(), name, min, range, max);
	}
	
}
