package com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt.ValidStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt.ValidWhileStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.BranchType;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.LoopType;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.state.VariableState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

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
	public ValidWhileStmtNode validate(ProblemList problems, Pointer<FunctionState> state) {
		Pointer<FunctionState> conditionState = state.copy();
		conditionState.update(FunctionState::updateVariables, VariableState::mayLoop);
		ValidExprNode<?> condition = this.condition.validate(problems, conditionState);
		if (condition == null)
			return null;
		
		Type conditionType = condition.getType();
		if (conditionType.isAny() || conditionType.asPrimitive() != PrimitiveType.BOOL) {
			problems.addError(this.condition.getCtx(), "Not a bool: " + conditionType.getTypeString());
			return null;
		}
		
		Pointer<FunctionState> whileTrueState = conditionState.copy();
		whileTrueState.update(function -> function.setLoopType(LoopType.WHILE));
		ValidStmtNode whileTrue = this.whileTrue.validate(problems, whileTrueState);
		if (whileTrue == null)
			return null;
		
		conditionState.merge(whileTrueState,
				condition.isConstant() && !condition.getConstant().asByteTag().asBoolean()
						? BranchType.WONT_EXECUTE : BranchType.MAY_EXECUTE);
		state.merge(conditionState, BranchType.WILL_EXECUTE);
		
		return new ValidWhileStmtNode(this, state.get(), condition, whileTrue);
	}
	
}
