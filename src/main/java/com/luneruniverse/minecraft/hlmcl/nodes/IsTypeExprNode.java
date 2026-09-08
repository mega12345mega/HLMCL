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

public class IsTypeExprNode extends ExprNode {
	
	private final PrimitiveType type;
	private final ExprNode expr;
	
	public IsTypeExprNode(ParserRuleContext ctx, PrimitiveType type, ExprNode expr) {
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
	public IsTypeExprNode simplifyNonConstant(DatapackOutput datapack, FunctionOutput function) {
		return new IsTypeExprNode(getCtx(), type, expr.simplify(datapack, function));
	}
	
	@Override
	public void compileTo(ProblemList problems, DatapackOutput datapack, FunctionOutput function) {
		expr.compileTo(problems, datapack, function);
		
		switch (type) {
			case BOOL -> {
				function.println("data modify storage hlmcl:data temp.1 set from storage hlmcl:data stack[-1]");
				function.println("execute store result storage hlmcl:data temp.2 byte 1 run data modify storage hlmcl:data stack[-1] set value 0b");
				function.println("execute store result storage hlmcl:data temp.1 byte 1 run data modify storage hlmcl:data temp.1 set value 1b");
				function.println("execute store result storage hlmcl:data stack[-1] byte 1 run compute default integer {type:sub,left:1,right:{type:min,inputs:[{type:storage,storage:\"hlmcl:data\",path:\"temp.1\"},{type:storage,storage:\"hlmcl:data\",path:\"temp.2\"}]}}");
			}
			case BYTE, SHORT, LONG, DOUBLE -> {
				function.println("data modify storage hlmcl:data temp.1 set value \"\""); // Complex types won't modify temp.1
				function.println("data modify storage hlmcl:data temp.1 set string storage hlmcl:data stack[-1] -1");
				function.println("execute store result storage hlmcl:data stack[-1] byte 1 run data modify storage hlmcl:data temp.1 set value \"" + switch (type) {
					case BYTE -> "b";
					case SHORT -> "s";
					case LONG -> "L";
					case DOUBLE -> "d";
					default -> throw new AssertionError();
				} + "\"");
				function.printNot();
			}
			case INT, FLOAT -> {
				function.println("data modify storage hlmcl:data temp.1 set compute default " + type.getLongComputeTypeString() + " {type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}");
				function.println("execute store result storage hlmcl:data stack[-1] byte 1 run data modify storage hlmcl:data temp.1 set from storage hlmcl:data stack[-1]");
				function.printNot();
			}
			case STRING -> {
				function.println("data modify storage hlmcl:data temp.1 set value \"\""); // Complex types won't modify temp.1
				function.println("data modify storage hlmcl:data temp.1 set string storage hlmcl:data stack[-1]");
				function.println("execute store result storage hlmcl:data stack[-1] byte 1 run data modify storage hlmcl:data stack[-1] set from storage hlmcl:data temp.1");
				function.printNot();
			}
			case LIST -> {
				function.println("execute store result storage hlmcl:data stack[-1] byte 1 run data modify storage hlmcl:data stack[-1] append value \"\"");
			}
			case BLIST, ILIST, LLIST -> {
				function.println("execute store result storage hlmcl:data temp.1 byte 1 run data modify storage hlmcl:data stack[-1] append value \"\"");
				function.println("execute store result storage hlmcl:data temp.2 byte 1 run data modify storage hlmcl:data stack[-1] append value 0b");
				function.println("execute store result storage hlmcl:data temp.3 byte 1 run data modify storage hlmcl:data stack[-1][-1] set value 0" + switch (type) {
					case BLIST -> "b";
					case ILIST -> "";
					case LLIST -> "L";
					default -> throw new AssertionError();
				});
				// Require {1: false, 2: true, 3: false}
				function.println(
						"execute store result storage hlmcl:data stack[-1] byte 1 run compute default integer {type:min,inputs:[" +
						"{type:sub,left:1,right:{type:storage,storage:\"hlmcl:data\",path:\"temp.1\"}}," +
						"{type:storage,storage:\"hlmcl:data\",path:\"temp.2\"}," +
						"{type:sub,left:1,right:{type:storage,storage:\"hlmcl:data\",path:\"temp.3\"}}]}");
			}
			case COMPOUND -> {
				function.println("data modify storage hlmcl:data stack[-1].key set value 0");
				function.println("execute store result storage hlmcl:data stack[-1] byte 1 run data remove storage hlmcl:data stack[-1].key");
			}
		}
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
		return PrimitiveType.BOOL;
	}
	
	@Override
	public boolean isConstant(DatapackOutput datapack, FunctionOutput function) {
		if (expr.isConstant(datapack, function))
			return true;
		
		Type exprType = expr.getType(datapack, function);
		return type.isSuperSetOf(exprType) || !exprType.isSuperSetOf(type);
	}
	
	@Override
	public Tag<?> calcConstant(DatapackOutput datapack, FunctionOutput function) {
		if (expr.isConstant(datapack, function)) {
			Tag<?> actualTag = expr.calcConstant(datapack, function);
			PrimitiveType actualInputType = PrimitiveType.forTag(actualTag);
			
			if (type == actualInputType)
				return new ByteTag(true);
			
			if (type == PrimitiveType.BOOL && actualInputType == PrimitiveType.BYTE) {
				byte actualValue = ((ByteTag) actualTag).asByte();
				if (actualValue == 0 || actualValue == 1)
					return new ByteTag(true);
			}
			
			return new ByteTag(false);
		}
		
		Type exprType = expr.getType(datapack, function);
		if (type.isSuperSetOf(exprType))
			return new ByteTag(true);
		if (!exprType.isSuperSetOf(type))
			return new ByteTag(false);
		throw new AssertionError();
	}
	
	@Override
	public String toString() {
		return "(is_type_expr " + type + " " + expr + ")";
	}
	
}
