package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.List;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidInlineIfExprNode extends ValidExprNode<Tag> {
	
	private final ValidExprNode<?> condition;
	private final ValidExprNode<?> ifTrue;
	private final ValidExprNode<?> ifFalse;
	
	public ValidInlineIfExprNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> condition, ValidExprNode<?> ifTrue, ValidExprNode<?> ifFalse) {
		super(syntax, state);
		this.condition = condition;
		this.ifTrue = ifTrue;
		this.ifFalse = ifFalse;
	}
	
	@Override
	public String getName() {
		return "inline_if_expr";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, condition.toTree(), ifTrue.toTree(), ifFalse.toTree());
	}
	
	@Override
	protected ValidInlineIfExprNode simplifyNonConstant() {
		return new ValidInlineIfExprNode(getSyntax(), getState(), condition.simplify(), ifTrue.simplify(), ifFalse.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		condition.compileTo(function);
		
		function.println("data modify storage hlmcl:data temp.1 set from storage hlmcl:data stack[-1]");
		function.printPopStack();
		
		FunctionOutput ifTrueFunction = function.getBundle().newHelper();
		ifTrue.compileTo(ifTrueFunction);
		ifTrueFunction.println("data modify storage hlmcl:data temp.1 set value 1");
		function.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"temp.1\"},test:1} run " + ifTrueFunction.getCallString());
		
		FunctionOutput ifFalseFunction = function.getBundle().newHelper();
		ifFalse.compileTo(ifFalseFunction);
		function.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"temp.1\"},test:0} run " + ifFalseFunction.getCallString());
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		if (!condition.isConstant()) {
			if (ifTrue.hasSideEffects() || ifFalse.hasSideEffects())
				return List.of(new ValidWrappedSideEffectExprNode<>(getSyntax(), getState(), this));
			return condition.getSideEffects();
		}
		
		if (condition.getConstant().asByteTag().asBoolean())
			return Stream.concat(condition.getSideEffects().stream(), ifTrue.getSideEffects().stream()).toList();
		else
			return Stream.concat(condition.getSideEffects().stream(), ifFalse.getSideEffects().stream()).toList();
	}
	
	@Override
	protected Type calcType() {
		return ifTrue.getType().getCommonParent(ifFalse.getType());
	}
	
	@Override
	protected Tag calcConstant() {
		if (!condition.isConstant())
			return null;
		
		return (condition.getConstant().asByteTag().asBoolean() ? ifTrue : ifFalse).getConstantOrNull();
	}
	
}
