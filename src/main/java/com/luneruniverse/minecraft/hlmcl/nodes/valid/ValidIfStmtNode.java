package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

import io.github.ensgijs.nbt.tag.ByteTag;

public class ValidIfStmtNode extends ValidStmtNode {
	
	private final ValidExprNode<?> condition;
	private final ValidStmtNode ifTrue;
	private final ValidStmtNode ifFalse;
	
	public ValidIfStmtNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state, ValidExprNode<?> condition, ValidStmtNode ifTrue, ValidStmtNode ifFalse) {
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
			if (((ByteTag) condition.getConstant()).asBoolean())
				return ifTrue.simplify();
			else
				return ifFalse == null ? new ValidNoOpStmtNode(getSyntax(), getState()) : ifFalse.simplify();
		}
		return new ValidIfStmtNode(getSyntax(), getState(), condition.simplify(), ifTrue.simplify(), ifFalse == null ? null : ifFalse.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		condition.compileTo(function);
		
		FunctionOutput ifTrueFunction = function.getBundle().newHelper();
		ifTrue.compileTo(ifTrueFunction);
		function.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"},test:1} run function " +
				function.getBundle().getDatapack().getNamespace() + ":" + ifTrueFunction.getPath());
		
		if (ifFalse != null) {
			FunctionOutput ifFalseFunction = function.getBundle().newHelper();
			ifFalse.compileTo(ifFalseFunction);
			function.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"},test:0} run function " +
					function.getBundle().getDatapack().getNamespace() + ":" + ifFalseFunction.getPath());
		}
		
		function.printPopStack();
	}
	
	@Override
	public boolean hasSideEffects() {
		return ifTrue.hasSideEffects() || ifFalse != null && ifFalse.hasSideEffects();
	}
	
}
