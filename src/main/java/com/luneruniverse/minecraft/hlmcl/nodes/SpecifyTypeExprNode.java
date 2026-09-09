package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.ByteTag;
import io.github.ensgijs.nbt.tag.Tag;

public class SpecifyTypeExprNode extends ExprNode {
	
	private final PrimitiveType type;
	private final ExprNode expr;
	
	public SpecifyTypeExprNode(ParserRuleContext ctx, PrimitiveType type, ExprNode expr) {
		super(ctx);
		this.type = type;
		this.expr = expr;
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		if (!expr.validate(problems, function))
			return false;
		
		Type exprType = expr.getType(function);
		
		if (!exprType.isSuperSetOf(type) && !type.isSuperSetOf(exprType)) {
			problems.addProblem(getCtx(), "Type of argument is incompatible with '" + type.getTypeString() + "': " + exprType.getTypeString());
			return false;
		}
		
		return true;
	}
	
	@Override
	public SpecifyTypeExprNode simplifyNonConstant(FunctionOutput function) {
		return new SpecifyTypeExprNode(getCtx(), type, expr.simplify(function));
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		expr.compileTo(function);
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
	public PrimitiveType getType(FunctionOutput function) {
		return type;
	}
	
	@Override
	public boolean isConstant(FunctionOutput function) {
		if (!expr.isConstant(function))
			return false;
		
		// Prevent ClassCastException by pushing invalid casts to Minecraft
		
		Tag<?> actualTag = expr.calcConstant(function);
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
	public Tag<?> calcConstant(FunctionOutput function) {
		return expr.calcConstant(function);
	}
	
	@Override
	public String toString() {
		return "(specify_type_expr " + type + " " + expr + ")";
	}
	
}
