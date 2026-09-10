package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.Tag;

public class AssignmentExprNode extends SideEffectExprNode {
	
	private final String name;
	private final ExprNode value;
	
	public AssignmentExprNode(ParserRuleContext ctx, String name, ExprNode value) {
		super(ctx);
		this.name = name;
		this.value = value;
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		boolean varExists = function.hasLocalVar(name);
		if (!varExists)
			problems.addProblem(getCtx(), "Variable is not defined");
		
		if (!value.validate(problems, function))
			return false;
		
		if (!varExists)
			return false;
		
		Type varType = function.getLocalVar(name).getType();
		Type valueType = value.getType(function);
		if (!varType.isSuperSetOf(valueType)) {
			problems.addProblem(value.getCtx(), "Doesn't fit into type '" + varType.getTypeString() + "': " + valueType.getTypeString());
			return false;
		}
		
		if (value.isConstant(function))
			function.getLocalVar(name).setKnownValue(value.calcConstant(function));
		else
			function.getLocalVar(name).setValueUnknown();
		
		return true;
	}
	
	@Override
	public AssignmentExprNode simplifyNonConstant(FunctionOutput function) {
		ExprNode simplifiedValue = value.simplify(function);
		AssignmentExprNode simplified = new AssignmentExprNode(getCtx(), name, simplifiedValue);
		
		if (simplifiedValue.isConstant(function))
			function.getLocalVar(name).setKnownValue(simplifiedValue.calcConstant(function));
		else
			function.getLocalVar(name).setValueUnknown();
		
		return simplified;
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		value.compileTo(function);
		function.println("data modify storage hlmcl:data localvars." + name + " set from storage hlmcl:data stack[-1]");
		
		if (value.isConstant(function))
			function.getLocalVar(name).setKnownValue(value.calcConstant(function));
		else
			function.getLocalVar(name).setValueUnknown();
	}
	
	@Override
	public Type getType(FunctionOutput function) {
		return value.getType(function);
	}
	
	@Override
	public boolean isConstant(FunctionOutput function) {
		return value.isConstant(function);
	}
	
	@Override
	public Tag<?> calcConstant(FunctionOutput function) {
		return value.calcConstant(function);
	}
	
	@Override
	public String toString() {
		return "(assignment_expr " + name + " " + value + ")";
	}
	
}
