package com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidConcatPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxConcatPathElementNode extends SyntaxPathElementNode<ValidConcatPathElementNode> {
	
	private final List<SyntaxPathElementNode<?>> elements;
	
	public SyntaxConcatPathElementNode(ParserRuleContext ctx, List<SyntaxPathElementNode<?>> elements) {
		if (elements.isEmpty())
			throw new IllegalArgumentException("elements cannot be empty");
		
		super(ctx);
		this.elements = elements;
	}
	
	@Override
	public String getName() {
		return "concat_path_element";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, elements.stream().map(SyntaxNode::toTree).toList());
	}
	
	@Override
	public ValidConcatPathElementNode validate(ProblemList problems, Pointer<FunctionState> state) {
		boolean valid = true;
		List<ValidPathElementNode<?>> elements = new ArrayList<>();
		
		for (SyntaxPathElementNode<?> syntaxElement : this.elements) {
			ValidPathElementNode<?> element = syntaxElement.validate(problems, state);
			elements.add(element);
			valid &= (element != null);
		}
		
		if (!valid)
			return null;
		
		return new ValidConcatPathElementNode(this, state.get(), elements);
	}
	
}
