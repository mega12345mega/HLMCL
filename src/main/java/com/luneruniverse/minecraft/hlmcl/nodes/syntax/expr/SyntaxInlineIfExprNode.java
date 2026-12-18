package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidInlineIfExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.BranchType;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxInlineIfExprNode extends SyntaxExprNode<ValidInlineIfExprNode> {
	
	private final SyntaxExprNode<?> condition;
	private final SyntaxExprNode<?> ifTrue;
	private final SyntaxExprNode<?> ifFalse;
	
	public SyntaxInlineIfExprNode(ParserRuleContext ctx, SyntaxExprNode<?> condition, SyntaxExprNode<?> ifTrue, SyntaxExprNode<?> ifFalse) {
		super(ctx);
		this.condition = condition;
		this.ifTrue = ifTrue;
		this.ifFalse = ifFalse;
	}
	
	@Override
	public String getName() {
		return "inline_if_expr";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, condition.toTree(), ifTrue.toTree(), ifFalse.toTree());
	}
	
	@Override
	public ValidInlineIfExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> condition = this.condition.validate(problems, state);
		if (condition == null)
			return null;
		
		Type conditionType = condition.getType();
		if (conditionType.isAny() || conditionType.asPrimitive() != PrimitiveType.BOOL) {
			problems.addError(this.condition.getCtx(), "Not a bool: " + conditionType.getTypeString());
			return null;
		}
		
		Pointer<FunctionState> ifTrueState = state.copy();
		ValidExprNode<?> ifTrue = this.ifTrue.validate(problems, ifTrueState);
		
		Pointer<FunctionState> ifFalseState = state.copy();
		ValidExprNode<?> ifFalse = this.ifFalse.validate(problems, ifFalseState);
		
		if (ifTrue == null || ifFalse == null)
			return null;
		
		if (condition.isConstant()) {
			if (condition.getConstant().asByteTag().asBoolean()) {
				state.merge(ifTrueState, BranchType.WILL_EXECUTE);
				state.merge(ifFalseState, BranchType.WONT_EXECUTE);
			} else {
				state.merge(ifTrueState, BranchType.WONT_EXECUTE);
				state.merge(ifFalseState, BranchType.WILL_EXECUTE);
			}
		} else {
			state.merge(ifTrueState, BranchType.MAY_EXECUTE);
			state.merge(ifFalseState, BranchType.MAY_EXECUTE);
		}
		
		return new ValidInlineIfExprNode(this, state.get(), condition, ifTrue, ifFalse);
	}
	
}
