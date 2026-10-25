package com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidCompoundKeyPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidListFilterPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidListIndexPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class SyntaxExprPathElementNode extends SyntaxPathElementNode<ValidPathElementNode<?>> {
	
	private final SyntaxExprNode<?> key;
	private final SyntaxExprNode<?> filter;
	
	public SyntaxExprPathElementNode(ParserRuleContext ctx, SyntaxExprNode<?> key, SyntaxExprNode<?> filter) {
		super(ctx);
		this.key = key;
		this.filter = filter;
	}
	
	@Override
	public String getName() {
		return "expr_path_element";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		if (filter == null)
			return new Tree<>(this, key.toTree());
		return new Tree<>(this, key.toTree(), filter.toTree());
	}
	
	@Override
	public ValidPathElementNode<?> validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> key = this.key.validate(problems, state);
		ValidExprNode<?> filter = (this.filter == null ? null : this.filter.validate(problems, state));
		
		if (key == null || this.filter != null && filter == null)
			return null;
		
		if (key.getType().isAny()) {
			problems.addError(this.key.getCtx(), "Type of key is unknown");
			return null;
		}
		
		switch (key.getType().asPrimitive()) {
			case BYTE, SHORT, INT, LONG -> {
				if (filter != null) {
					problems.addError(getCtx(), "List index path elements cannot have a compound filter");
					return null;
				}
				
				return new ValidListIndexPathElementNode(this, state.get(), key);
			}
			case STRING -> {
				if (filter != null) {
					if (filter.getType().isAny() || filter.getType().asPrimitive() != PrimitiveType.COMPOUND) {
						problems.addError(this.filter.getCtx(), "Not a compound: " + filter.getType().getTypeString());
						return null;
					}
				}
				
				return new ValidCompoundKeyPathElementNode(this, state.get(), key, filter);
			}
			case COMPOUND -> {
				if (filter != null) {
					problems.addError(getCtx(), "List filter path elements cannot have an additional compound filter");
					return null;
				}
				
				return new ValidListFilterPathElementNode(this, state.get(), key);
			}
			default -> {
				problems.addError(this.key.getCtx(), "Not an int-like, string, or compound type: " + key.getType().getTypeString());
				return null;
			}
		}
	}
	
}
