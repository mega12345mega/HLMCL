package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.SyntaxSelectorNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidAssignmentExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.ValidSelectorNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemLevel;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxAssignmentExprNode extends SyntaxExprNode<ValidAssignmentExprNode> {
	
	private final SyntaxSelectorNode<?> selector;
	private final SyntaxExprNode<?> value;
	
	public SyntaxAssignmentExprNode(ParserRuleContext ctx, SyntaxSelectorNode<?> selector, SyntaxExprNode<?> value) {
		super(ctx);
		this.selector = selector;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "assignment_expr";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, selector.toTree(), value.toTree());
	}
	
	@Override
	public ValidAssignmentExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> value = this.value.validate(problems, state);
		ValidSelectorNode selector = this.selector.validate(problems, state);
		
		if (value == null || selector == null)
			return null;
		
		Type endType = selector.getEndType();
		Type valueType = value.getType();
		if (!endType.isSuperSetOf(valueType)) {
			problems.addError(this.value.getCtx(), "Doesn't fit into type '" + endType.getTypeString() + "': " + valueType.getTypeString());
			return null;
		}
		
		if (selector.rootBugApplies())
			problems.addProblem(ProblemLevel.WARNING, getCtx(), "Minecraft doesn't support modifying the root (see MC-161555 and MC-268393)");
		
		selector.setValue(state, value.getConstantOrNull());
		
		return new ValidAssignmentExprNode(this, state.get(), selector, value);
	}
	
}
