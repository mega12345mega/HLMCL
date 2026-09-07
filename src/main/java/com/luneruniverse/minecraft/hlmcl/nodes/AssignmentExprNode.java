package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.Optional;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.ProblemList;

import net.querz.nbt.tag.Tag;

public class AssignmentExprNode extends ExprNode {
	
	private final String name;
	private final ExprNode value;
	
	public AssignmentExprNode(ParserRuleContext context, String name, ExprNode value) {
		super(context);
		this.name = name;
		this.value = value;
	}
	
	@Override
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		boolean varExists = function.hasLocalVar(name);
		if (!varExists)
			problems.addProblem(getContext(), "Variable is not defined");
		
		value.validate(problems, datapack, function);
		
		if (varExists) {
			PrimitiveType varType = function.getLocalVarType(name);
			PrimitiveType valueType = value.getType(datapack, function);
			if (varType != valueType)
				problems.addProblem(value.getContext(), "Not the type '" + varType.getTypeString() + "': " + valueType.getTypeString());
		}
	}
	
	@Override
	public PrimitiveType getType(DatapackOutput datapack, FunctionOutput function) {
		return value.getType(datapack, function);
	}
	
	@Override
	public Optional<Tag<?>> preCompute(DatapackOutput datapack, FunctionOutput function) {
		return value.preCompute(datapack, function);
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		value.compileTo(problems, datapack, function);
		function.println("data modify storage hlmcl:data localvars." + name + " set from storage hlmcl:data stack[-1]");
	}
	
	@Override
	public String toString() {
		return "(assignment_expr " + name + " " + value + ")";
	}
	
}
