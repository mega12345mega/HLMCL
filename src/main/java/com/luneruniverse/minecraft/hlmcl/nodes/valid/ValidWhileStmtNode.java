package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

import io.github.ensgijs.nbt.tag.ByteTag;

public class ValidWhileStmtNode extends ValidStmtNode {
	
	private final ValidExprNode<?> condition;
	private final ValidStmtNode whileTrue;
	
	public ValidWhileStmtNode(SyntaxNode<?> syntax, Pointer<FunctionState> state, ValidExprNode<?> condition, ValidStmtNode whileTrue) {
		super(syntax, state);
		this.condition = condition;
		this.whileTrue = whileTrue;
	}
	
	@Override
	public String getName() {
		return "while_stmt";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, condition.toTree(), whileTrue.toTree());
	}
	
	@Override
	public ValidStmtNode simplify() {
		if (condition.isConstant() && !((ByteTag) condition.getConstant()).asBoolean()) {
			if (condition.hasSideEffects())
				return new ValidExprStmtNode(getSyntax(), getState(), condition.simplify());
			return new ValidNoOpStmtNode(getSyntax(), getState());
		}
		return new ValidWhileStmtNode(getSyntax(), getState(), condition.simplify(), whileTrue.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		FunctionOutput whileFunction = function.getBundle().newHelper();
		
		condition.compileTo(whileFunction);
		whileFunction.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"},test:0} run return run data remove storage hlmcl:data stack[-1]");
		whileFunction.printPopStack();
		whileTrue.compileTo(whileFunction);
		whileFunction.printHelperFunction(whileFunction);
		
		function.printHelperFunction(whileFunction);
	}
	
	@Override
	public boolean hasSideEffects() {
		return condition.hasSideEffects() || whileTrue.hasSideEffects();
	}
	
}
