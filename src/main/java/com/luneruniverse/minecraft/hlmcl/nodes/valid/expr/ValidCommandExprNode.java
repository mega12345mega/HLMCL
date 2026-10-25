package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nodes.CommandOutput;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidCommandExprNode extends ValidSideEffectExprNode<IntTag> {
	
	private final CommandOutput output;
	private final String command;
	
	public ValidCommandExprNode(SyntaxNode<?> syntax, FunctionState state, CommandOutput output, String command) {
		super(syntax, state);
		this.output = output;
		this.command = command;
	}
	
	@Override
	public String getName() {
		return "command_expr:" + output + ":" + new StringTag(command);
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this);
	}
	
	@Override
	protected ValidCommandExprNode simplifyNonConstant() {
		return this;
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.println("data modify storage hlmcl:data stack append value 0");
		function.println("execute store " + output.name().toLowerCase() + " storage hlmcl:data stack[-1] int 1 run " + command);
	}
	
	@Override
	protected Type calcType() {
		return PrimitiveType.INT;
	}
	
	@Override
	protected IntTag calcConstant() {
		return null;
	}
	
}
