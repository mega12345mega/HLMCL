package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.ReturnPossibilities;
import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

import io.github.ensgijs.nbt.tag.ByteTag;

public class ValidIfStmtNode extends ValidStmtNode {
	
	private final ValidExprNode<?> condition;
	private final ValidStmtNode ifTrue;
	private final ValidStmtNode ifFalse;
	
	public ValidIfStmtNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> condition, ValidStmtNode ifTrue, ValidStmtNode ifFalse) {
		super(syntax, state);
		this.condition = condition;
		this.ifTrue = ifTrue;
		this.ifFalse = ifFalse;
	}
	
	@Override
	public String getName() {
		return "if_stmt";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		if (ifFalse == null)
			return new Tree<>(this, condition.toTree(), ifTrue.toTree());
		return new Tree<>(this, condition.toTree(), ifTrue.toTree(), ifFalse.toTree());
	}
	
	@Override
	public ValidStmtNode simplify() {
		if (condition.isConstant()) {
			List<ValidStmtNode> stmts = new ArrayList<>();
			stmts.add(new ValidExprStmtNode(condition.getSyntax(), condition.getState(), condition));
			if (((ByteTag) condition.getConstant()).asBoolean())
				stmts.add(ifTrue);
			else if (ifFalse != null)
				stmts.add(ifFalse);
			return new ValidGroupStmtNode(getSyntax(), getState(), stmts).simplify();
		}
		return new ValidIfStmtNode(getSyntax(), getState(), condition.simplify(), ifTrue.simplify(), ifFalse == null ? null : ifFalse.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		condition.compileTo(function);
		
		FunctionOutput ifTrueFunction = function.getBundle().newHelper();
		ifTrue.compileTo(ifTrueFunction);
		function.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"},test:1} run " + ifTrueFunction.getCallString());
		
		if (ifFalse != null) {
			FunctionOutput ifFalseFunction = function.getBundle().newHelper();
			ifFalse.compileTo(ifFalseFunction);
			function.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"},test:0} run " + ifFalseFunction.getCallString());
		}
		
		function.printPopStack();
		
		function.println("execute unless predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"return_type\"},test:0} run return 0");
	}
	
	@Override
	public boolean hasSideEffects() {
		return condition.hasSideEffects() || ifTrue.hasSideEffects() || ifFalse != null && ifFalse.hasSideEffects();
	}
	
	@Override
	protected ReturnPossibilities calcReturnPossibilities(FunctionState state) {
		Optional<Boolean> conditionConstant = Util.getBoolExprConstant(condition);
		
		ReturnPossibilities ifTruePossibilities = ifTrue.getReturnPossibilities();
		
		if (ifFalse == null)
			return ifTruePossibilities.forContainingIf(conditionConstant);
		
		ReturnPossibilities ifFalsePossibilities = ifFalse.getReturnPossibilities();
		
		if (ifTruePossibilities.isGuaranteed() && ifFalsePossibilities.isGuaranteed() &&
				ifTruePossibilities.getGuaranteed() == ifFalsePossibilities.getGuaranteed()) {
			return ifTruePossibilities;
		}
		
		return ifTruePossibilities.forContainingIf(conditionConstant).followedBy(
				ifFalse.getReturnPossibilities().forContainingIf(conditionConstant.map(value -> !value)));
	}
	
}
