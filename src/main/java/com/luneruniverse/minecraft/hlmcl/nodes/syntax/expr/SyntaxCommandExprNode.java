package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.CommandOutput;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.macro.SyntaxMacroNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidCommandExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.macro.ValidMacroNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxCommandExprNode extends SyntaxExprNode<ValidCommandExprNode> {
	
	private final CommandOutput output;
	private final SyntaxMacroNode<?> command;
	
	public SyntaxCommandExprNode(ParserRuleContext ctx, CommandOutput output, SyntaxMacroNode<?> command) {
		super(ctx);
		this.output = output;
		this.command = command;
	}
	
	@Override
	public String getName() {
		return "command_expr:" + output;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, command.toTree());
	}
	
	@Override
	public ValidCommandExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidMacroNode command = this.command.validate(problems, state);
		
		if (command == null)
			return null;
		
		return new ValidCommandExprNode(this, state.get(), output, command);
	}
	
}
