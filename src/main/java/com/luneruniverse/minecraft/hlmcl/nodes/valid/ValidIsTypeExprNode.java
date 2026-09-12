package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.ByteTag;
import io.github.ensgijs.nbt.tag.Tag;

public class ValidIsTypeExprNode extends ValidExprNode<ByteTag> {
	
	private final PrimitiveType type;
	private final ValidExprNode<?> expr;
	
	public ValidIsTypeExprNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state, PrimitiveType type, ValidExprNode<?> expr) {
		super(syntax, state);
		this.type = type;
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "is_type_expr:" + type;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	protected ValidIsTypeExprNode simplifyNonConstant() {
		return new ValidIsTypeExprNode(getSyntax(), getState(), type, expr.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		expr.compileTo(function);
		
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
	public List<? extends ValidSideEffectExprNode<?>> getSideEffects() {
		return expr.getSideEffects();
	}
	
	@Override
	protected Type calcType(Pointer<LocalVarState> state) {
		return PrimitiveType.BOOL;
	}
	
	@Override
	protected ByteTag calcConstant(Pointer<LocalVarState> state) {
		if (expr.isConstant()) {
			Tag<?> actualTag = expr.getConstant();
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
		
		Type exprType = expr.getType();
		if (type.isSuperSetOf(exprType))
			return new ByteTag(true);
		if (!exprType.isSuperSetOf(type))
			return new ByteTag(false);
		
		return null;
	}
	
}
