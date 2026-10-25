package com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt.ValidIfStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt.ValidStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.BranchType;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxIfStmtNode extends SyntaxStmtNode<ValidIfStmtNode> {
	
	private final SyntaxExprNode<?> condition;
	private final SyntaxStmtNode<?> ifTrue;
	private final SyntaxStmtNode<?> ifFalse;
	
	public SyntaxIfStmtNode(ParserRuleContext ctx, SyntaxExprNode<?> condition, SyntaxStmtNode<?> ifTrue, SyntaxStmtNode<?> ifFalse) {
		super(ctx);
		this.condition = condition;
		this.ifTrue = ifTrue;
		this.ifFalse = ifFalse;
	}
	
	@Override
	public String getName() {
		return "if_stmt";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		if (ifFalse == null)
			return new Tree<>(this, condition.toTree(), ifTrue.toTree());
		return new Tree<>(this, condition.toTree(), ifTrue.toTree(), ifFalse.toTree());
	}
	
	@Override
	public ValidIfStmtNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> condition = this.condition.validate(problems, state);
		if (condition == null)
			return null;
		
		Type conditionType = condition.getType();
		if (conditionType.isAny() || conditionType.asPrimitive() != PrimitiveType.BOOL) {
			problems.addError(this.condition.getCtx(), "Not a bool: " + conditionType.getTypeString());
			return null;
		}
		
		Pointer<FunctionState> ifTrueState = state.copy();
		ValidStmtNode ifTrue = this.ifTrue.validate(problems, ifTrueState);
		
		Pointer<FunctionState> ifFalseState = state.copy();
		ValidStmtNode ifFalse = (this.ifFalse == null ? null : this.ifFalse.validate(problems, ifFalseState));
		
		if (ifTrue == null || this.ifFalse != null && ifFalse == null)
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
		
		return new ValidIfStmtNode(this, state.get(), condition, ifTrue, ifFalse);
	}
	
}
