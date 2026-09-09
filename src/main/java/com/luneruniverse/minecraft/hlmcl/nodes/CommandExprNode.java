package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

import io.github.ensgijs.nbt.tag.IntTag;

public class CommandExprNode extends SideEffectExprNode {
	
	public enum Output {
		RESULT,
		SUCCESS
	}
	
	private final Output output;
	private final String command;
	
	public CommandExprNode(ParserRuleContext ctx, Output output, String command) {
		super(ctx);
		this.output = output;
		this.command = command;
	}
	
	@Override
	public void validate(ProblemList problems, FunctionOutput function) {}
	
	@Override
	public CommandExprNode simplifyNonConstant(FunctionOutput function) {
		return this;
	}
	
	@Override
	public void compileTo(ProblemList problems, FunctionOutput function) {
		function.println("data modify storage hlmcl:data stack append value 0");
		function.println("execute store " + output.name().toLowerCase() + " storage hlmcl:data stack[-1] int 1 run " + command);
	}
	
	@Override
	public PrimitiveType getType(FunctionOutput function) {
		return PrimitiveType.INT;
	}
	
	@Override
	public boolean isConstant(FunctionOutput function) {
		return false;
	}
	
	@Override
	public IntTag calcConstant(FunctionOutput function) {
		throw new AssertionError();
	}
	
	@Override
	public String toString() {
		return "(command_expr " + output + " \"" + command.replace("\\", "\\\\").replace("\"", "\\\"") + "\")";
	}
	
}
