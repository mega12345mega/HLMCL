package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidWhileStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.BranchType;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.LoopType;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.ByteTag;

public class SyntaxWhileStmtNode extends SyntaxStmtNode<ValidWhileStmtNode> {
	
	private final SyntaxExprNode<?> condition;
	private final SyntaxStmtNode<?> whileTrue;
	
	public SyntaxWhileStmtNode(ParserRuleContext ctx, SyntaxExprNode<?> condition, SyntaxStmtNode<?> whileTrue) {
		super(ctx);
		this.condition = condition;
		this.whileTrue = whileTrue;
	}
	
	@Override
	public String getName() {
		return "while_stmt";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, condition.toTree(), whileTrue.toTree());
	}
	
	@Override
	public ValidWhileStmtNode validate(ProblemList problems, FunctionState state) {
		FunctionState conditionState = state.copyAndBranch(BranchType.MAY_LOOP);
		ValidExprNode<?> condition = this.condition.validate(problems, conditionState);
		if (condition == null)
			return null;
		
		Type conditionType = condition.getType();
		if (conditionType.isAny() || conditionType.asPrimitive() != PrimitiveType.BOOL) {
			problems.addProblem(this.condition.getCtx(), "Not a bool: " + conditionType.getTypeString());
			return null;
		}
		
		FunctionState whileTrueState = conditionState.copyAndBranch(
				condition.isConstant() && !((ByteTag) condition.getConstant()).asBoolean() ? BranchType.WONT_EXECUTE : BranchType.MAY_EXECUTE);
		ValidStmtNode whileTrue = this.whileTrue.validate(problems, whileTrueState.withInnermostLoopType(LoopType.WHILE));
		if (whileTrue == null)
			return null;
		
		return new ValidWhileStmtNode(this, state, condition, whileTrue);
	}
	
}
