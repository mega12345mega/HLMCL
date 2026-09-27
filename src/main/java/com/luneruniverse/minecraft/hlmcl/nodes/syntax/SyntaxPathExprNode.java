package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SequencedMap;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.PathElementConcatMode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidDynamicPathExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxPathExprNode extends SyntaxExprNode<ValidDynamicPathExprNode> {
	
	private final SequencedMap<SyntaxExprNode<?>, PathElementConcatMode> names;
	
	public SyntaxPathExprNode(ParserRuleContext ctx, SequencedMap<SyntaxExprNode<?>, PathElementConcatMode> names) {
		if (names.isEmpty())
			throw new IllegalArgumentException("names cannot be empty");
		
		super(ctx);
		this.names = names;
	}
	
	@Override
	public String getName() {
		return "syntax_path_expr";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, names.keySet().stream().map(SyntaxNode::toTree).toList());
	}
	
	@Override
	public ValidDynamicPathExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		boolean valid = true;
		SequencedMap<ValidExprNode<?>, PathElementConcatMode> names = new LinkedHashMap<>();
		
		for (Map.Entry<SyntaxExprNode<?>, PathElementConcatMode> entry : this.names.entrySet()) {
			ValidExprNode<?> name = entry.getKey().validate(problems, state);
			if (name == null) {
				valid = false;
				continue;
			}
			names.put(name, entry.getValue());
			
			Type nameType = name.getType();
			
			if (nameType.isAny()) {
				problems.addProblem(entry.getKey().getCtx(), "Type of path element is unknown");
				valid = false;
				continue;
			}
			
			PrimitiveType namePrimitiveType = nameType.asPrimitive();
			
			if (entry.getValue() == PathElementConcatMode.NORMAL) {
				if (!namePrimitiveType.isLikeString() && !namePrimitiveType.isLikeInt()) {
					problems.addProblem(entry.getKey().getCtx(), "Not a string or int-like number: " + namePrimitiveType.getTypeString());
					valid = false;
				}
			} else {
				if (!namePrimitiveType.isLikeString()) {
					problems.addProblem(entry.getKey().getCtx(), "Not a string: " + namePrimitiveType.getTypeString());
					valid = false;
				}
			}
		}
		
		if (!valid)
			return null;
		
		return new ValidDynamicPathExprNode(this, state.get(), names);
	}
	
}
