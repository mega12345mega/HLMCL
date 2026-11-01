package com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement.SyntaxPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidEntitySelectorStringExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.ValidEntitySelectorNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemLevel;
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
			problems.addError(this.target.getCtx(), "Not a string: " + target.getType().getTypeString());
			return null;
		}
		
		if (target instanceof ValidEntitySelectorStringExprNode entitySelectorStringExpr) {
			if (!entitySelectorStringExpr.mayHaveLimit1())
				problems.addProblem(ProblemLevel.WARNING, this.target.getCtx(), "This must select at most 1 entity");
		}
		
		if (path == null)
			return null;
		
		return new ValidEntitySelectorNode(this, state.get(), target, path);
	}
	
}
