package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import java.util.Collections;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidConstantExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxLiteralExprNode<T extends Tag> extends SyntaxExprNode<ValidConstantExprNode<T>> {
	
	private final Type type;
	private final T value;
	
	public SyntaxLiteralExprNode(ParserRuleContext ctx, Type type, T value) {
		super(ctx);
		this.type = type;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "literal_expr:" + type.getTypeString() + ":" + value;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this);
	}
	
	@Override
	public ValidConstantExprNode<T> validate(ProblemList problems, Pointer<FunctionState> state) {
		return new ValidConstantExprNode<>(this, state.get(), Collections.emptyList(), type, value);
	}
	
}
