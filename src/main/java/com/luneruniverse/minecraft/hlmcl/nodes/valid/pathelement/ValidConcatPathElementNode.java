package com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.ConcatPathElement;
import com.luneruniverse.minecraft.hlmcl.path.PathElement;
import com.luneruniverse.minecraft.hlmcl.path.PathTarget;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidConcatPathElementNode extends ValidPathElementNode<ConcatPathElement> {
	
	private final List<ValidPathElementNode<?>> elements;
	
	public ValidConcatPathElementNode(SyntaxNode<?> syntax, FunctionState state, List<ValidPathElementNode<?>> elements) {
		if (elements.isEmpty())
			throw new IllegalArgumentException("elements cannot be empty");
		
		super(syntax, state);
		this.elements = elements;
	}
	
	@Override
	public String getName() {
		return "concat_path_element";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, elements.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	protected ValidConcatPathElementNode simplifyNonConstant() {
		return new ValidConcatPathElementNode(getSyntax(), getState(), elements.stream().<ValidPathElementNode<?>>map(ValidPathElementNode::simplify).toList());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		boolean first = true;
		for (ValidPathElementNode<?> element : elements) {
			if (!first && element.requiresDot())
				function.getMacro().append(".");
			element.compileTo(function);
			first = false;
		}
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return elements.stream().flatMap(element -> element.getSideEffects().stream()).toList();
	}
	
	@Override
	protected ConcatPathElement calcConstant() {
		if (!elements.stream().allMatch(ValidPathElementNode::isConstant))
			return null;
		
		return new ConcatPathElement(elements.stream().map(ValidPathElementNode::getConstant).toArray(PathElement[]::new));
	}
	
	@Override
	public PathTarget getTarget() {
		return elements.getFirst().getTarget();
	}
	
	@Override
	public boolean isRootFilter() {
		return elements.size() == 1 && elements.getFirst().isRootFilter();
	}
	
	@Override
	public boolean isValidArrayPath() {
		return elements.size() == 1 && elements.getFirst().isValidArrayPath();
	}
	
	@Override
	public boolean requiresDot() {
		return elements.getFirst().requiresDot();
	}
	
}
