package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.Optional;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.ProblemList;

import net.querz.nbt.tag.Tag;

public class ParenExprNode extends ExprNode {
	
	private final ExprNode expr;
	
	public ParenExprNode(ParserRuleContext context, ExprNode expr) {
		super(context);
		this.expr = expr;
	}
	
	public ExprNode getExpr() {
		return expr;
	}
	
	@Override
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		expr.validate(problems, datapack, function);
	}
	
	@Override
	public PrimitiveType getType(DatapackOutput datapack, FunctionOutput function) {
		return expr.getType(datapack, function);
	}
	
	@Override
	public Optional<Tag<?>> preCompute(DatapackOutput datapack, FunctionOutput function) {
		return expr.preCompute(datapack, function);
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		expr.compileTo(problems, datapack, function);
	}
	
	@Override
	public String toString() {
		return "(paren_expr " + expr + ")";
	}
	
}
