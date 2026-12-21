package com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt;

import com.luneruniverse.minecraft.hlmcl.ReturnPossibilities;
import com.luneruniverse.minecraft.hlmcl.ReturnType;
import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidWhileStmtNode extends ValidStmtNode {
	
	private final ValidExprNode<?> condition;
	private final ValidStmtNode whileTrue;
	
	public ValidWhileStmtNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> condition, ValidStmtNode whileTrue) {
		super(syntax, state);
		this.condition = condition;
		this.whileTrue = whileTrue;
	}
	
	@Override
	public Tree toTree() {
		return Tree.builder("while_stmt")
				.child("condition", condition)
				.child("while_true", whileTrue)
				.build();
	}
	
	@Override
	public ValidStmtNode simplify() {
		if (condition.isConstant() && !condition.getConstant().asByteTag().asBoolean()) {
			if (condition.hasSideEffects())
				return new ValidExprStmtNode(condition.getSyntax(), condition.getState(), condition.simplify());
			return new ValidNoOpStmtNode(getSyntax(), getState());
		}
		return new ValidWhileStmtNode(getSyntax(), getState(), condition.simplify(), whileTrue.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		FunctionOutput whileTrueFunction = function.getBundle().newHelper();
		whileTrue.compileTo(whileTrueFunction);
		
		FunctionOutput whileFunction = function.getBundle().newHelper();
		condition.compileTo(whileFunction);
		whileFunction.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"},test:0} run return run data remove storage hlmcl:data stack[-1]");
		whileFunction.printPopStack();
		whileFunction.printHelperFunction(whileTrueFunction);
		whileFunction.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"return_type\"},test:" + ReturnType.NONE.ordinal() + "} run return run " + whileFunction.getCallString());
		whileFunction.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"return_type\"},test:" + ReturnType.DONE.ordinal() + "} run return run data modify storage hlmcl:data return_type set value 0");
		whileFunction.println("execute unless predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"return_type\"},test:" + ReturnType.NEXT.ordinal() + "} run return 0");
		whileFunction.println("data modify storage hlmcl:data return_type set value 0");
		whileFunction.printHelperFunction(whileFunction);
		
		function.printHelperFunction(whileFunction);
		function.println("execute unless predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"return_type\"},test:0} run return 0");
	}
	
	@Override
	public boolean hasSideEffects() {
		// Looping forever is a side effect
		return true;
	}
	
	@Override
	protected ReturnPossibilities calcReturnPossibilities() {
		return whileTrue.getReturnPossibilities().onlyWhile(Util.getBoolExprConstant(condition));
	}
	
}
