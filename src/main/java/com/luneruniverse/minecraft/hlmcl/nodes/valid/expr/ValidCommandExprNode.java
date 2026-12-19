package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.nodes.CommandOutput;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.macro.ValidMacroNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidCommandExprNode extends ValidSideEffectExprNode<IntTag> {
	
	private final CommandOutput output;
	private final ValidMacroNode command;
	
	public ValidCommandExprNode(SyntaxNode<?> syntax, FunctionState state, CommandOutput output, ValidMacroNode command) {
		super(syntax, state);
		this.output = output;
		this.command = command;
	}
	
	@Override
	public String getName() {
		return "command_expr:" + output;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, command.toTree());
	}
	
	@Override
	protected ValidCommandExprNode simplifyNonConstant() {
		return new ValidCommandExprNode(getSyntax(), getState(), output, command.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.println("data modify storage hlmcl:data stack append value " + output.getType().newDefaultTag());
		
		function.pushRawMacro();
		function.getMacro().append("execute store " + output.name().toLowerCase() + " storage hlmcl:data ");
		function.getMacro().appendStackReference(-1);
		function.getMacro().append(" " + output.getType().getNumberTypeString() + " 1 run ");
		command.compileTo(function);
		function.popMacro();
	}
	
	@Override
	protected Type calcType() {
		return output.getType();
	}
	
	@Override
	protected IntTag calcConstant() {
		return null;
	}
	
}
