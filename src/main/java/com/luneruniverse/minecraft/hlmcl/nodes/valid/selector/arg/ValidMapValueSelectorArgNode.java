package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.EntitySelectorLimit;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;

public class ValidMapValueSelectorArgNode extends ValidSelectorArgNode {
	
	private final String name;
	private final List<ValidSelectorArgNode> args;
	
	public ValidMapValueSelectorArgNode(SyntaxNode<?> syntax, FunctionState state, String name, List<ValidSelectorArgNode> args) {
		super(syntax, state);
		this.name = name;
		this.args = args;
	}
	
	@Override
	public String getName() {
		return "map_value_selector_arg:" + name;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, args.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	public ValidMapValueSelectorArgNode simplifyNonConstant() {
		return new ValidMapValueSelectorArgNode(getSyntax(), getState(), name, args.stream().map(ValidSelectorArgNode::simplify).toList());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.getMacro().append(name);
		
		function.getMacro().append("={");
		
		for (int i = 0; i < args.size(); i++) {
			if (i != 0)
				function.getMacro().append(",");
			args.get(i).compileTo(function);
		}
		
		function.getMacro().append("}");
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return args.stream().flatMap(arg -> arg.getSideEffects().stream()).toList();
	}
	
	@Override
	protected String calcConstant() {
		if (!args.stream().allMatch(ValidSelectorArgNode::isConstant))
			return null;
		
		StringBuilder builder = new StringBuilder(name);
		
		builder.append("={");
		
		for (int i = 0; i < args.size(); i++) {
			if (i != 0)
				builder.append(',');
			builder.append(args.get(i).getConstant());
		}
		
		builder.append('}');
		
		return builder.toString();
	}
	
	@Override
	public EntitySelectorLimit getEntityLimit() {
		return EntitySelectorLimit.NO_SET;
	}
	
}
