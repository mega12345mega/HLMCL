package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidIfStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.BranchType;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.ByteTag;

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
			problems.addProblem(this.condition.getCtx(), "Not a bool: " + conditionType.getTypeString());
			return null;
		}
		
		BranchType ifTrueBranchType;
		if (condition.isConstant())
			ifTrueBranchType = (((ByteTag) condition.getConstant()).asBoolean() ? BranchType.WILL_EXECUTE : BranchType.WONT_EXECUTE);
		else
			ifTrueBranchType = BranchType.MAY_EXECUTE;
		
		ValidStmtNode ifTrue = this.ifTrue.validate(problems, state.copyAndBranch(ifTrueBranchType));
		ValidStmtNode ifFalse = (this.ifFalse == null ? null : this.ifFalse.validate(problems, state.copyAndBranch(ifTrueBranchType.invert())));
		
		if (ifTrue == null || this.ifFalse != null && ifFalse == null)
			return null;
		
		return new ValidIfStmtNode(this, state, condition, ifTrue, ifFalse);
	}
	
}
