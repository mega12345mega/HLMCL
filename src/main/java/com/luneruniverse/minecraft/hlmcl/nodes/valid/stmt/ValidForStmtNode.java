package com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt;

import java.util.List;
import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.ReturnPossibilities;
import com.luneruniverse.minecraft.hlmcl.ReturnType;
import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidForStmtNode extends ValidStmtNode {
	
	private final ValidStmtNode init;
	private final ValidExprNode<?> condition;
	private final ValidStmtNode update;
	private final ValidStmtNode forTrue;
	
	public ValidForStmtNode(SyntaxNode<?> syntax, FunctionState state, ValidStmtNode init, ValidExprNode<?> condition, ValidStmtNode update, ValidStmtNode forTrue) {
		super(syntax, state);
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
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, init.toTree(), condition.toTree(), update.toTree(), forTrue.toTree());
	}
	
	@Override
	public ValidStmtNode simplify() {
		if (condition.isConstant() && !condition.getConstant().asByteTag().asBoolean()) {
			return new ValidGroupStmtNode(getSyntax(), getState(),
					List.of(init, new ValidExprStmtNode(condition.getSyntax(), condition.getState(), condition))).simplify();
		}
		return new ValidForStmtNode(getSyntax(), getState(), init.simplify(), condition.simplify(), update.simplify(), forTrue.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		FunctionOutput forTrueFunction = function.getBundle().newHelper();
		forTrue.compileTo(forTrueFunction);
		
		FunctionOutput returnNoneFunction = function.getBundle().newHelper();
		update.compileTo(returnNoneFunction);
		
		FunctionOutput returnNextFunction = function.getBundle().newHelper();
		returnNextFunction.println("data modify storage hlmcl:data return_type set value 0");
		returnNextFunction.printHelperFunction(returnNoneFunction);
		
		FunctionOutput forFunction = function.getBundle().newHelper();
		condition.compileTo(forFunction);
		forFunction.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"},test:0} run return run data remove storage hlmcl:data stack[-1]");
		forFunction.printPopStack();
		forFunction.printHelperFunction(forTrueFunction);
		forFunction.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"return_type\"},test:" + ReturnType.NONE.ordinal() + "} run return run " + returnNoneFunction.getCallString());
		forFunction.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"return_type\"},test:" + ReturnType.DONE.ordinal() + "} run return run data modify storage hlmcl:data return_type set value 0");
		forFunction.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"return_type\"},test:" + ReturnType.NEXT.ordinal() + "} run return run " + returnNextFunction.getCallString());
		forFunction.println("execute unless predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"return_type\"},test:" + ReturnType.REDO.ordinal() + "} run return 0");
		forFunction.println("data modify storage hlmcl:data return_type set value 0");
		forFunction.printHelperFunction(forFunction);
		
		returnNoneFunction.printHelperFunction(forFunction);
		
		init.compileTo(function);
		function.printHelperFunction(forFunction);
		function.println("execute unless predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"return_type\"},test:0} run return 0");
	}
	
	@Override
	public boolean hasSideEffects() {
		// Looping forever is a side effect
		return true;
	}
	
	@Override
	protected ReturnPossibilities calcReturnPossibilities() {
		ReturnPossibilities initPossibilities = init.getReturnPossibilities();
		if (initPossibilities.isGuaranteed())
			return initPossibilities;
		
		Optional<Boolean> conditionConstant = Util.getBoolExprConstant(condition);
		ReturnPossibilities updatePossibilities = update.getReturnPossibilities();
		ReturnPossibilities forTruePossibilities = forTrue.getReturnPossibilities();
		
		if (forTruePossibilities.isGuaranteed()) {
			if (forTruePossibilities.isGuaranteedOneOf(ReturnType.EXIT, ReturnType.RETURN))
				return initPossibilities.followedBy(forTruePossibilities.onlyIf(conditionConstant));
			if (forTruePossibilities.isGuaranteedOneOf(ReturnType.DONE, ReturnType.REDO))
				return initPossibilities;
			if (forTruePossibilities.isGuaranteedOneOf(ReturnType.NEXT))
				return initPossibilities.followedBy(updatePossibilities.onlyIf(conditionConstant));
		}
		
		return initPossibilities.followedBy(forTruePossibilities.onlyWhile(conditionConstant))
				.followedBy(updatePossibilities.onlyIf(conditionConstant.filter(value -> !value ||
						!forTruePossibilities.getPossible().contains(ReturnType.DONE) &&
						!forTruePossibilities.getPossible().contains(ReturnType.REDO))));
	}
	
}
