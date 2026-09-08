package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

import net.querz.nbt.tag.Tag;

public class AssignmentExprNode extends SideEffectExprNode {
	
	private final String name;
	private final ExprNode value;
	
	public AssignmentExprNode(ParserRuleContext ctx, String name, ExprNode value) {
		super(ctx);
		this.name = name;
		this.value = value;
	}
	
	@Override
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		boolean varExists = function.hasLocalVar(name);
		if (!varExists)
			problems.addProblem(getCtx(), "Variable is not defined");
		
		value.validate(problems, datapack, function);
		
		if (varExists) {
			PrimitiveType varType = function.getLocalVar(name).getType();
			PrimitiveType valueType = value.getType(datapack, function);
			if (varType != valueType)
				problems.addProblem(value.getCtx(), "Not the type '" + varType.getTypeString() + "': " + valueType.getTypeString());
		}
	}
	
	@Override
	public AssignmentExprNode simplifyNonConstant(DatapackOutput datapack, FunctionOutput function) {
		ExprNode simplifiedValue = value.simplify(datapack, function);
		AssignmentExprNode simplified = new AssignmentExprNode(getCtx(), name, simplifiedValue);
		
		if (simplifiedValue.isConstant(datapack, function))
			function.getLocalVar(name).setKnownValue(simplifiedValue.calcConstant(datapack, function));
		else
			function.getLocalVar(name).setValueUnknown();
		
		return simplified;
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		value.compileTo(problems, datapack, function);
		function.println("data modify storage hlmcl:data localvars." + name + " set from storage hlmcl:data stack[-1]");
	}
	
	@Override
	public PrimitiveType getType(DatapackOutput datapack, FunctionOutput function) {
		return value.getType(datapack, function);
	}
	
	@Override
	public boolean isConstant(DatapackOutput datapack, FunctionOutput function) {
		return value.isConstant(datapack, function);
	}
	
	@Override
	public Tag<?> calcConstant(DatapackOutput datapack, FunctionOutput function) {
		return value.calcConstant(datapack, function);
	}
	
	@Override
	public String toString() {
		return "(assignment_expr " + name + " " + value + ")";
	}
	
}
