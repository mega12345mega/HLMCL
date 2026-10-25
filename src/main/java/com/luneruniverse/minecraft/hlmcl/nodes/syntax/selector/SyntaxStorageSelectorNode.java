package com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement.SyntaxPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.ValidStorageSelectorNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemLevel;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class SyntaxStorageSelectorNode extends SyntaxSelectorNode<ValidStorageSelectorNode> {
	
	private final SyntaxExprNode<?> identifier;
	private final SyntaxPathElementNode<?> path;
	
	public SyntaxStorageSelectorNode(ParserRuleContext ctx, SyntaxExprNode<?> identifier, SyntaxPathElementNode<?> path) {
		super(ctx);
		this.identifier = identifier;
		this.path = path;
	}
	
	@Override
	public String getName() {
		return "storage_selector";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, identifier.toTree(), path.toTree());
	}
	
	@Override
	public ValidStorageSelectorNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> identifier = this.identifier.validate(problems, state);
		ValidPathElementNode<?> path = this.path.validate(problems, state);
		
		if (identifier == null)
			return null;
		
		if (identifier.getType().isAny() || identifier.getType().asPrimitive() != PrimitiveType.STRING) {
			problems.addError(identifier.getSyntax().getCtx(), "Not a string: " + identifier.getType().getTypeString());
			return null;
		}
		
		if (path == null)
			return null;
		
		if (identifier.isConstant() && identifier.getConstant().asStringTag().getValue().equals("hlmcl:data"))
			problems.addProblem(ProblemLevel.WARNING, getCtx(), "Accessing hlmcl:data is very dangerous");
		
		return new ValidStorageSelectorNode(this, state.get(), identifier, path);
	}
	
}
