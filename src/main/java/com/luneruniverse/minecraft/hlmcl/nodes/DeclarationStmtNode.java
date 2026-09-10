package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class DeclarationStmtNode extends StmtNode {
	
	private final Type type;
	private final String name;
	private final ExprNode value;
	
	public DeclarationStmtNode(ParserRuleContext ctx, Type type, String name, ExprNode value) {
		super(ctx);
		this.type = type;
		this.name = name;
		this.value = value;
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		boolean duplicate = function.hasLocalVar(name);
		if (duplicate)
			problems.addProblem(getCtx(), "Duplicate local variable");
		else
			function.addLocalVar(name, getCtx(), type);
		
		if (!value.validate(problems, function))
			return false;
		
		Type valueType = value.getType(function);
		if (!type.isSuperSetOf(valueType)) {
			problems.addProblem(value.getCtx(), "Doesn't fit into type '" + type.getTypeString() + "': " + valueType.getTypeString());
			return false;
		}
		
		if (value.isConstant(function))
			function.getLocalVar(name).setKnownValue(value.calcConstant(function));
		else
			function.getLocalVar(name).setValueUnknown();
		
		return !duplicate;
	}
	
	@Override
	public DeclarationStmtNode simplify(FunctionOutput function) {
		ExprNode simplifiedValue = value.simplify(function);
		DeclarationStmtNode simplified = new DeclarationStmtNode(getCtx(), type, name, simplifiedValue);
		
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
		function.printPopStack();
		
		if (value.isConstant(function))
			function.getLocalVar(name).setKnownValue(value.calcConstant(function));
		else
			function.getLocalVar(name).setValueUnknown();
	}
	
	@Override
	public boolean hasSideEffects() {
		return true;
	}
	
	@Override
	public List<DeclarationStmtNode> getSideEffects() {
		return List.of(this);
	}
	
	@Override
	public String toString() {
		return "(declaration_stmt " + type + " " + name + " " + value + ")";
	}
	
}
