package com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg.ValidAdvancementCriterionSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class SyntaxAdvancementCriterionSelectorArgNode extends SyntaxSelectorArgNode<ValidAdvancementCriterionSelectorArgNode> {
	
	private final SyntaxExprNode<?> criterion;
	private final SyntaxExprNode<?> value;
	
	public SyntaxAdvancementCriterionSelectorArgNode(ParserRuleContext ctx, SyntaxExprNode<?> criterion, SyntaxExprNode<?> value) {
		super(ctx);
		this.criterion = criterion;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "advancement_criterion_selector_arg";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, criterion.toTree(), value.toTree());
	}
	
	@Override
	public ValidAdvancementCriterionSelectorArgNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> criterion = this.criterion.validate(problems, state);
		ValidExprNode<?> value = this.value.validate(problems, state);
		
		boolean valid = true;
		
		if (criterion != null) {
			if (criterion.getType().isAny() || criterion.getType().asPrimitive() != PrimitiveType.STRING) {
				problems.addError(this.criterion.getCtx(), "Not a string: " + criterion.getType().getTypeString());
				valid = false;
			}
			
			if (criterion.isConstant()) {
				String constant = criterion.getConstant().asStringTag().getValue();
				if (StringTag.isQuoteRequired(constant)) {
					problems.addError(this.criterion.getCtx(), "Advancement criterions must be an unquoted string (see MC-139908), but this requires quotes: " + constant);
					valid = false;
				}
			}
		}
		
		if (value != null) {
			if (value.getType().isAny() || value.getType().asPrimitive() != PrimitiveType.BOOL) {
				problems.addError(this.value.getCtx(), "Not a bool: " + value.getType().getTypeString());
				return null;
			}
		}
		
		if (!valid || criterion == null || value == null)
			return null;
		
		return new ValidAdvancementCriterionSelectorArgNode(this, state.get(), criterion, value);
	}
	
}
