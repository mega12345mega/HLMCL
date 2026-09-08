package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class DeclarationStmtNode extends StmtNode {
	
	private final PrimitiveType type;
	private final String name;
	private final ExprNode value;
	
	public DeclarationStmtNode(ParserRuleContext ctx, PrimitiveType type, String name, ExprNode value) {
		super(ctx);
		this.type = type;
		this.name = name;
		this.value = value;
	}
	
	@Override
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		if (function.hasLocalVar(name))
			problems.addProblem(getCtx(), "Duplicate local variable");
		else
			function.addLocalVar(name, getCtx(), type);
		
		value.validate(problems, datapack, function);
		
		PrimitiveType valueType = value.getType(datapack, function);
		if (type != valueType)
			problems.addProblem(value.getCtx(), "Not the type '" + type.getTypeString() + "': " + valueType.getTypeString());
	}
	
	@Override
	public DeclarationStmtNode simplify(DatapackOutput datapack, FunctionOutput function) {
		ExprNode simplifiedValue = value.simplify(datapack, function);
		DeclarationStmtNode simplified = new DeclarationStmtNode(getCtx(), type, name, simplifiedValue);
		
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
		function.popStack();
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
