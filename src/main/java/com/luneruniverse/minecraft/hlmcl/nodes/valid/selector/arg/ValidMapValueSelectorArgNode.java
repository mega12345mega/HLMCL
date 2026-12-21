package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.EntitySelectorLimit;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidMapValueSelectorArgNode extends ValidSelectorArgNode {
	
	private final String name;
	private final List<ValidSelectorArgNode> args;
	
	public ValidMapValueSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, String name, List<ValidSelectorArgNode> args) {
		super(syntax, state, false);
		this.name = name;
		this.args = args;
	}
	
	@Override
	public Tree toDefaultTree() {
		return Tree.builder("map_value_selector_arg")
				.attr("name", name)
				.children("arg", args)
				.build();
	}
	
	@Override
	protected ValidMapValueSelectorArgNode simplifyNonConstant() {
		return new ValidMapValueSelectorArgNode(getSyntax(), getState(), name, args.stream().map(ValidSelectorArgNode::simplify).toList());
	}
	
	@Override
	public void compileTo(MacroOutput macro, boolean inlineConstants, boolean calcConstant) {
		macro.append(name);
		
		macro.append("={");
		
		for (int i = 0; i < args.size(); i++) {
			if (i != 0)
				macro.append(",");
			args.get(i).compileTo(macro, calcConstant);
		}
		
		macro.append("}");
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return args.stream().flatMap(arg -> arg.getSideEffects().stream()).toList();
	}
	
	@Override
	public EntitySelectorLimit getEntityLimit() {
		return EntitySelectorLimit.NO_SET;
	}
	
}
