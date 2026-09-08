package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import net.querz.nbt.tag.ByteTag;
import net.querz.nbt.tag.Tag;

public class SpecifyTypeExprNode extends ExprNode {
	
	private final PrimitiveType type;
	private final ExprNode expr;
	
	public SpecifyTypeExprNode(ParserRuleContext ctx, PrimitiveType type, ExprNode expr) {
		super(ctx);
		this.type = type;
		this.expr = expr;
	}
	
	@Override
	public void validate(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		expr.validate(problems, datapack, function);
		
		Type exprType = expr.getType(datapack, function);
		
		if (!exprType.isSuperSetOf(type) && !type.isSuperSetOf(exprType))
			problems.addProblem(getCtx(), "Type of argument is incompatible with '" + type.getTypeString() + "': " + exprType.getTypeString());
	}
	
	@Override
	public SpecifyTypeExprNode simplifyNonConstant(DatapackOutput datapack, FunctionOutput function) {
		return new SpecifyTypeExprNode(getCtx(), type, expr.simplify(datapack, function));
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		expr.compileTo(problems, datapack, function);
	}
	
	@Override
	public boolean hasSideEffects() {
		return expr.hasSideEffects();
	}
	
	@Override
	public List<? extends SideEffectExprNode> getSideEffects() {
		return expr.getSideEffects();
	}
	
	@Override
	public PrimitiveType getType(DatapackOutput datapack, FunctionOutput function) {
		return type;
	}
	
	@Override
	public boolean isConstant(DatapackOutput datapack, FunctionOutput function) {
		if (!expr.isConstant(datapack, function))
			return false;
		
		// Prevent ClassCastException by pushing invalid casts to Minecraft
		
		Tag<?> actualTag = expr.calcConstant(datapack, function);
		PrimitiveType actualInputType = PrimitiveType.forTag(actualTag);
		
		if (type == actualInputType)
			return true;
		
		if (type == PrimitiveType.BOOL && actualInputType == PrimitiveType.BYTE) {
			byte actualValue = ((ByteTag) actualTag).asByte();
			if (actualValue == 0 || actualValue == 1)
				return true;
		}
		
		return false;
	}
	
	@Override
	public Tag<?> calcConstant(DatapackOutput datapack, FunctionOutput function) {
		return expr.calcConstant(datapack, function);
	}
	
	@Override
	public String toString() {
		return "(specify_type_expr " + type + " " + expr + ")";
	}
	
}
