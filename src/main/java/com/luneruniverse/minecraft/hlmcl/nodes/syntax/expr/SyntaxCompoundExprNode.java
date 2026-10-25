package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SequencedMap;
import java.util.stream.Stream;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidCompoundExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class SyntaxCompoundExprNode extends SyntaxExprNode<ValidCompoundExprNode> {
	
	private final SequencedMap<SyntaxExprNode<?>, SyntaxExprNode<?>> entries;
	
	public SyntaxCompoundExprNode(ParserRuleContext ctx, SequencedMap<SyntaxExprNode<?>, SyntaxExprNode<?>> entries) {
		super(ctx);
		this.entries = entries;
	}
	
	@Override
	public String getName() {
		return "compound_expr";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, entries.entrySet().stream()
				.flatMap(entry -> Stream.of(entry.getKey(), entry.getValue())).map(SyntaxNode::toTree).toList());
	}
	
	@Override
	public ValidCompoundExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		boolean valid = true;
		SequencedMap<ValidExprNode<?>, ValidExprNode<?>> entries = new LinkedHashMap<>();
		
		for (Map.Entry<SyntaxExprNode<?>, SyntaxExprNode<?>> entry : this.entries.entrySet()) {
			ValidExprNode<?> value = entry.getValue().validate(problems, state);
			ValidExprNode<?> key = entry.getKey().validate(problems, state);
			
			if (key == null) {
				valid = false;
				continue;
			}
			
			if (key.getType().isAny() || key.getType().asPrimitive() != PrimitiveType.STRING) {
				problems.addError(entry.getKey().getCtx(), "Not a string: " + key.getType().getTypeString());
				valid = false;
				continue;
			}
			
			if (value == null) {
				valid = false;
				continue;
			}
			
			entries.put(key, value);
		}
		
		if (!valid)
			return null;
		
		return new ValidCompoundExprNode(this, state.get(), entries);
	}
	
}
