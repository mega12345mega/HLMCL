package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.globals.FunctionGlobal;
import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidInvokeExprNode extends ValidSideEffectExprNode<Tag> {
	
	private final FunctionGlobal target;
	private final List<ValidExprNode<?>> args;
	
	public ValidInvokeExprNode(SyntaxNode<?> syntax, FunctionState state, FunctionGlobal target, List<ValidExprNode<?>> args) {
		super(syntax, state);
		this.target = target;
		this.args = args;
	}
	
	@Override
	public String getName() {
		return "invoke_expr:" + target.getName();
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, args.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	protected ValidInvokeExprNode simplifyNonConstant() {
		return new ValidInvokeExprNode(getSyntax(), getState(), target, args.stream().<ValidExprNode<?>>map(ValidExprNode::simplify).toList());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		for (ValidExprNode<?> arg : args)
			arg.compileTo(function);
		
		function.println("function " + function.getBundle().getDatapack().getNamespace() + ":" + target.getName() + (target.isEntrypoint() ? "/1" : ""));
		function.println("execute unless predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"return_type\"},test:0} run return 0");
	}
	
	@Override
	protected Type calcType() {
		return target.getReturnType() == null ? PrimitiveType.INT : target.getReturnType();
	}
	
	@Override
	protected Tag calcConstant() {
		return target.getReturnType() == null ? new IntTag() : null;
	}
	
}
