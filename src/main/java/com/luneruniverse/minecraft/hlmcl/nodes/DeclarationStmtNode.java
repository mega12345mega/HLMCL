package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.ProblemList;

public class DeclarationStmtNode extends StmtNode {
	
	private final PrimitiveType type;
	private final String name;
	private final ExprNode value;
	
	public DeclarationStmtNode(ParserRuleContext context, PrimitiveType type, String name, ExprNode value) {
		super(context);
		this.type = type;
		this.name = name;
		this.value = value;
	}
	
	@Override
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		if (function.hasLocalVar(name))
			problems.addProblem(getContext(), "Duplicate local variable");
		else
			function.addLocalVar(name, type);
		
		value.validate(problems, datapack, function);
		
		PrimitiveType valueType = value.getType(datapack, function);
		if (type != valueType)
			problems.addProblem(value.getContext(), "Not the type '" + type.getTypeString() + "': " + valueType.getTypeString());
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		value.compileTo(problems, datapack, function);
		function.println("data modify storage hlmcl:data localvars." + name + " set from storage hlmcl:data stack[-1]");
		function.popStack();
	}
	
	@Override
	public String toString() {
		return "(declaration_stmt " + type + " " + name + " " + value + ")";
	}
	
}
