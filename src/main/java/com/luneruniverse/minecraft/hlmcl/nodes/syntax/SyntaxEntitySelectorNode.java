package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidEntitySelectorNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class SyntaxEntitySelectorNode extends SyntaxSelectorNode<ValidEntitySelectorNode> {
	
	private final SyntaxExprNode<?> target;
	private final SyntaxPathElementNode<?> path;
	
	public SyntaxEntitySelectorNode(ParserRuleContext ctx, SyntaxExprNode<?> target, SyntaxPathElementNode<?> path) {
		super(ctx);
		this.target = target;
		this.path = path;
	}
	
	@Override
	public String getName() {
		return "entity_selector";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, target.toTree(), path.toTree());
	}
	
	@Override
	public ValidEntitySelectorNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> target = this.target.validate(problems, state);
		ValidPathElementNode<?> path = this.path.validate(problems, state);
		
		if (target == null)
			return null;
		
		if (target.getType().isAny() || target.getType().asPrimitive() != PrimitiveType.STRING) {
			problems.addError(target.getSyntax().getCtx(), "Not a string: " + target.getType().getTypeString());
			return null;
		}
		
		if (path == null)
			return null;
		
		return new ValidEntitySelectorNode(this, state.get(), target, path);
	}
	
}
