package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidListExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class SyntaxListExprNode extends SyntaxExprNode<ValidListExprNode> {
	
	private final PrimitiveType type;
	private final List<SyntaxExprNode<?>> entries;
	
	public SyntaxListExprNode(ParserRuleContext ctx, PrimitiveType type, List<SyntaxExprNode<?>> entries) {
		if (!type.isLikeList())
			throw new IllegalArgumentException("Not list-like: " + type);
		
		super(ctx);
		this.type = type;
		this.entries = entries;
	}
	
	@Override
	public String getName() {
		return "list_expr:" + type.getTypeString();
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, entries.stream().map(SyntaxNode::toTree).toList());
	}
	
	@Override
	public ValidListExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		boolean valid = true;
		List<ValidExprNode<?>> entries = new ArrayList<>();
		
		entryLoop: for (SyntaxExprNode<?> syntaxEntry : this.entries) {
			ValidExprNode<?> entry = syntaxEntry.validate(problems, state);
			
			if (entry == null) {
				valid = false;
				continue;
			}
			
			switch (type) {
				case LIST -> {}
				case BLIST -> {
					if (entry.getType().isAny() || entry.getType().asPrimitive() != PrimitiveType.BYTE) {
						problems.addError(syntaxEntry.getCtx(), "Not a byte: " + entry.getType().getTypeString());
						valid = false;
						continue entryLoop;
					}
				}
				case ILIST -> {
					if (entry.getType().isAny() || entry.getType().asPrimitive() != PrimitiveType.INT) {
						problems.addError(syntaxEntry.getCtx(), "Not an int: " + entry.getType().getTypeString());
						valid = false;
						continue entryLoop;
					}
				}
				case LLIST -> {
					if (entry.getType().isAny() || entry.getType().asPrimitive() != PrimitiveType.LONG) {
						problems.addError(syntaxEntry.getCtx(), "Not a long: " + entry.getType().getTypeString());
						valid = false;
						continue entryLoop;
					}
				}
				default -> throw new AssertionError();
			}
			
			entries.add(entry);
		}
		
		if (!valid)
			return null;
		
		return new ValidListExprNode(this, state.get(), type, entries);
	}
	
}
