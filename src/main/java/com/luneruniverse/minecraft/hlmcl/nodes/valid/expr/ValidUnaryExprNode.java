package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.ByteTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.UnaryOperator;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidUnaryExprNode extends ValidExprNode<Tag> {
	
	private final UnaryOperator op;
	private final ValidExprNode<?> expr;
	
	public ValidUnaryExprNode(SyntaxNode<?> syntax, FunctionState state, UnaryOperator op, ValidExprNode<?> expr) {
		super(syntax, state);
		this.op = op;
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "unary_expr:" + op;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	protected ValidUnaryExprNode simplifyNonConstant() {
		return new ValidUnaryExprNode(getSyntax(), getState(), op, expr.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		expr.compileTo(function);
		
		switch (op) {
			case NEGATE -> {
				PrimitiveType type = expr.getType().asPrimitive();
				if (type.isLikeInt()) {
					function.println(
							"execute store result storage hlmcl:data stack[-1] " + type.getNumberTypeString() +
							" 1 run compute default integer {type:sub,left:0,right:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}}");
				} else {
					function.println("data modify storage hlmcl:data stack[-1] set compute default float {type:sub,left:0,right:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}}");
				}
			}
			case NOT -> function.printNot();
		}
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return expr.getSideEffects();
	}
	
	@Override
	protected Type calcType() {
		return expr.getType();
	}
	
	@Override
	protected Tag calcConstant() {
		if (!expr.isConstant())
			return null;
		
		Tag valueTag = expr.getConstant();
		
		return switch (op) {
			case NEGATE -> {
				PrimitiveType type = expr.getType().asPrimitive();
				if (type.isLikeInt()) {
					int value = valueTag.asNumberTag().asInt();
					yield type.newIntTag(value == Integer.MIN_VALUE ? 0 : 0 - value);
				} else if (type.isLikeFloat()) {
					float value = valueTag.asNumberTag().asFloat();
					float output = 0 - value;
					yield type.newFloatTag(Float.isFinite(output) ? output : 0);
				} else {
					throw new AssertionError();
				}
			}
			case NOT -> new ByteTag(!valueTag.asByteTag().asBoolean());
		};
	}
	
}
