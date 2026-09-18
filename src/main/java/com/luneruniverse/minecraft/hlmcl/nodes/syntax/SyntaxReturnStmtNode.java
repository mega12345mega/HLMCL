package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.ReturnType;
import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidReturnStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.LoopType;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxReturnStmtNode extends SyntaxStmtNode<ValidReturnStmtNode> {
	
	private final ReturnType type;
	private final SyntaxExprNode<?> value;
	
	public SyntaxReturnStmtNode(ParserRuleContext ctx, ReturnType type, SyntaxExprNode<?> value) {
		switch (type) {
			case NONE -> throw new IllegalArgumentException("type cannot be NONE");
			case EXIT -> {
				if (value == null)
					throw new IllegalArgumentException("type EXIT requires value");
			}
			case RETURN -> {}
			case DONE, NEXT, REDO -> {
				if (value != null)
					throw new IllegalArgumentException("type " + type + " requires no value");
			}
		}
		
		super(ctx);
		this.type = type;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "return_stmt:" + type;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		if (value == null)
			return new Tree<>(this);
		return new Tree<>(this, value.toTree());
	}
	
	@Override
	public ValidReturnStmtNode validate(ProblemList problems, FunctionState state) {
		ValidExprNode<?> value = (this.value == null ? null : this.value.validate(problems, state));
		
		switch (type) {
			case NONE -> throw new AssertionError();
			case EXIT -> {
				Type valueType = value.getType();
				if (valueType.isAny() || valueType.asPrimitive() != PrimitiveType.INT) {
					problems.addProblem(this.value.getCtx(), "Not an int: " + value.getType().getTypeString());
					return null;
				}
			}
			case RETURN -> {} // TODO check function return type
			case DONE, NEXT -> {
				if (state.getInnermostLoopType() == LoopType.NONE) {
					problems.addProblem(getCtx(), "Not allowed outside loop");
					return null;
				}
			}
			case REDO -> {
				switch (state.getInnermostLoopType()) {
					case NONE -> {
						problems.addProblem(getCtx(), "Not allowed outside for loop");
						return null;
					}
					case WHILE -> {
						problems.addProblem(getCtx(), "Not allowed inside while loop");
						return null;
					}
					case FOR -> {}
				}
			}
		}
		
		return new ValidReturnStmtNode(this, state, type, value);
	}
	
}
