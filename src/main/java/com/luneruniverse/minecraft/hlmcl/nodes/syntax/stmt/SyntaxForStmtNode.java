package com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt.ValidForStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt.ValidStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.BranchType;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.LoopType;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.state.VariableState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxForStmtNode extends SyntaxStmtNode<ValidForStmtNode> {
	
	private final SyntaxStmtNode<?> init;
	private final SyntaxExprNode<?> condition;
	private final SyntaxStmtNode<?> update;
	private final SyntaxStmtNode<?> forTrue;
	
	public SyntaxForStmtNode(ParserRuleContext ctx, SyntaxStmtNode<?> init, SyntaxExprNode<?> condition, SyntaxStmtNode<?> update, SyntaxStmtNode<?> forTrue) {
		super(ctx);
		this.init = init;
		this.condition = condition;
		this.update = update;
		this.forTrue = forTrue;
	}
	
	@Override
	public String getName() {
		return "for_stmt";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, init.toTree(), condition.toTree(), update.toTree(), forTrue.toTree());
	}
	
	@Override
	public ValidForStmtNode validate(ProblemList problems, Pointer<FunctionState> state) {
		Pointer<FunctionState> initState = state.copy();
		ValidStmtNode init = this.init.validate(problems, initState);
		if (init == null)
			return null;
		
		Pointer<FunctionState> conditionState = initState.copy();
		conditionState.update(FunctionState::updateVariables, VariableState::mayLoop);
		ValidExprNode<?> condition = this.condition.validate(problems, conditionState);
		if (condition == null)
			return null;
		
		Type conditionType = condition.getType();
		if (conditionType.isAny() || conditionType.asPrimitive() != PrimitiveType.BOOL) {
			problems.addError(this.condition.getCtx(), "Not a bool: " + conditionType.getTypeString());
			return null;
		}
		
		Pointer<FunctionState> conditionalState = conditionState.copy();
		
		Pointer<FunctionState> forTrueState = conditionalState.copy();
		forTrueState.update(function -> function.setLoopType(LoopType.FOR));
		ValidStmtNode forTrue = this.forTrue.validate(problems, forTrueState);
		conditionalState.merge(forTrueState, BranchType.WILL_EXECUTE);
		
		ValidStmtNode update = this.update.validate(problems, conditionalState);
		
		if (update == null || forTrue == null)
			return null;
		
		conditionState.merge(conditionalState,
				condition.isConstant() && !condition.getConstant().asByteTag().asBoolean()
						? BranchType.WONT_EXECUTE : BranchType.MAY_EXECUTE);
		initState.merge(conditionState, BranchType.WILL_EXECUTE);
		state.merge(initState, BranchType.WILL_EXECUTE);
		
		return new ValidForStmtNode(this, state.get(), init, condition, update, forTrue);
	}
	
}
