package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import java.util.Collections;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidConstantExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.Tag;

public class SyntaxLiteralExprNode<T extends Tag<?>> extends SyntaxExprNode<ValidConstantExprNode<T>> {
	
	private final Type type;
	private final T value;
	
	public SyntaxLiteralExprNode(ParserRuleContext ctx, Type type, T value) {
		super(ctx);
		this.type = type;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "literal_expr:" + type.getTypeString() + ":" + Util.toSNBT(value);
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this);
	}
	
	@Override
	public ValidConstantExprNode<T> validate(ProblemList problems, Pointer<FunctionState> state) {
		return new ValidConstantExprNode<>(this, state, Collections.emptyList(), type, value);
	}
	
}
