package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.ByteTag;
import io.github.ensgijs.nbt.tag.Tag;

public class ValidSpecifyTypeExprNode extends ValidExprNode<Tag<?>> {
	
	private final Type type;
	private final ValidExprNode<?> expr;
	
	public ValidSpecifyTypeExprNode(SyntaxNode<?> syntax, FunctionState state, Type type, ValidExprNode<?> expr) {
		super(syntax, state);
		this.type = type;
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "specify_type_expr:" + type.getTypeString();
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	protected ValidSpecifyTypeExprNode simplifyNonConstant() {
		return new ValidSpecifyTypeExprNode(getSyntax(), getState(), type, expr.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		expr.compileTo(function);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return expr.getSideEffects();
	}
	
	@Override
	protected Type calcType(FunctionState state) {
		return type;
	}
	
	@Override
	protected Tag<?> calcConstant(FunctionState state) {
		if (!expr.isConstant())
			return null;
		
		// Prevent ClassCastException by pushing invalid casts to Minecraft
		
		Tag<?> actualTag = expr.getConstant();
		
		if (type.isAny())
			return actualTag;
		
		PrimitiveType primitiveType = type.asPrimitive();
		PrimitiveType actualInputType = PrimitiveType.forTag(actualTag);
		
		if (primitiveType == actualInputType)
			return actualTag;
		
		if (primitiveType == PrimitiveType.BOOL && actualInputType == PrimitiveType.BYTE) {
			byte actualValue = ((ByteTag) actualTag).asByte();
			if (actualValue == 0 || actualValue == 1)
				return actualTag;
		}
		
		return null;
	}
	
}
