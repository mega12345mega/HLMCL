package com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Identifier;
import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg.ValidAdvancementSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg.ValidSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class SyntaxAdvancementSelectorArgNode extends SyntaxSelectorArgNode<ValidAdvancementSelectorArgNode> {
	
	private final SyntaxExprNode<?> name;
	private final SyntaxExprNode<?> boolValue;
	private final List<SyntaxSelectorArgNode<?>> criterionValue;
	
	private SyntaxAdvancementSelectorArgNode(ParserRuleContext ctx, SyntaxExprNode<?> name, SyntaxExprNode<?> boolValue, List<SyntaxSelectorArgNode<?>> criterionValue) {
		super(ctx);
		this.name = name;
		this.boolValue = boolValue;
		this.criterionValue = criterionValue;
	}
	public SyntaxAdvancementSelectorArgNode(ParserRuleContext ctx, SyntaxExprNode<?> name, SyntaxExprNode<?> boolValue) {
		this(ctx, name, boolValue, null);
	}
	public SyntaxAdvancementSelectorArgNode(ParserRuleContext ctx, SyntaxExprNode<?> name, List<SyntaxSelectorArgNode<?>> criterionValue) {
		this(ctx, name, null, criterionValue);
	}
	
	@Override
	public String getName() {
		return "advancement_selector_arg";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		List<Tree<SyntaxNode<?>>> children = new ArrayList<>();
		children.add(name.toTree());
		if (boolValue != null) {
			children.add(boolValue.toTree());
		} else {
			for (SyntaxSelectorArgNode<?> arg : criterionValue)
				children.add(arg.toTree());
		}
		return new Tree<>(this, children);
	}
	
	@Override
	public ValidAdvancementSelectorArgNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> name = this.name.validate(problems, state);
		ValidExprNode<?> boolValue = (this.boolValue == null ? null : this.boolValue.validate(problems, state));
		List<ValidSelectorArgNode> criterionValue = (this.criterionValue == null ? null : new ArrayList<>());
		
		boolean valid = (name != null && !(this.boolValue != null && boolValue == null));
		
		if (this.criterionValue != null) {
			for (SyntaxSelectorArgNode<?> syntaxArg : this.criterionValue) {
				ValidSelectorArgNode arg = syntaxArg.validate(problems, state);
				criterionValue.add(arg);
				valid &= (arg != null);
			}
		}
		
		if (name != null) {
			if (name.getType().isAny() || name.getType().asPrimitive() != PrimitiveType.STRING) {
				problems.addError(this.name.getCtx(), "Not a string: " + name.getType().getTypeString());
				valid = false;
			}
			
			if (name.isConstant()) {
				String constant = name.getConstant().asStringTag().getValue();
				if (!Identifier.isCharsAllowed(constant)) {
					problems.addError(this.name.getCtx(), "Advancement names must be an identifier, but this has characters not allowed in identifiers: " + constant);
					valid = false;
				}
			}
		}
		
		if (boolValue != null) {
			if (boolValue.getType().isAny() || boolValue.getType().asPrimitive() != PrimitiveType.BOOL) {
				problems.addError(this.boolValue.getCtx(), "Not a bool: " + boolValue.getType().getTypeString());
				return null;
			}
		}
		
		if (!valid)
			return null;
		
		if (boolValue != null)
			return new ValidAdvancementSelectorArgNode(this, state.get(), name, boolValue);
		else
			return new ValidAdvancementSelectorArgNode(this, state.get(), name, criterionValue);
	}
	
}
