package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nodes.CommandOutput;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidCommandExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

import io.github.ensgijs.nbt.tag.StringTag;

public class SyntaxCommandExprNode extends SyntaxExprNode<ValidCommandExprNode> {
	
	private final CommandOutput output;
	private final String command;
	
	public SyntaxCommandExprNode(ParserRuleContext ctx, CommandOutput output, String command) {
		super(ctx);
		this.output = output;
		this.command = command;
	}
	
	@Override
	public String getName() {
		return "command_expr:" + output + ":" + Util.toSNBT(new StringTag(command));
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this);
	}
	
	@Override
	public ValidCommandExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		return new ValidCommandExprNode(this, state, output, command);
	}
	
}
