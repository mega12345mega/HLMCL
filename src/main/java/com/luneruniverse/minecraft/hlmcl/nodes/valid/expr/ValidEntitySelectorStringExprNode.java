package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.arg.ValidSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidEntitySelectorStringExprNode extends ValidExprNode<StringTag> {
	
	private final String selector;
	private final List<ValidSelectorArgNode> args;
	
	public ValidEntitySelectorStringExprNode(SyntaxNode<?> syntax, FunctionState state, String selector, List<ValidSelectorArgNode> args) {
		super(syntax, state);
		this.selector = selector;
		this.args = args;
	}
	
	@Override
	public String getName() {
		return "entity_selector_string_expr:" + selector;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, args.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	protected ValidEntitySelectorStringExprNode simplifyNonConstant() {
		return new ValidEntitySelectorStringExprNode(getSyntax(), getState(), selector, args.stream().map(ValidSelectorArgNode::simplify).toList());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		if (args.isEmpty()) {
			function.println("data modify storage hlmcl:data stack append value " + StringTag.quoteIfRequired(selector));
			return;
		}
		
		function.pushMacro(true);
		function.getMacro().append(selector);
		function.getMacro().append("[");
		
		for (int i = 0; i < args.size(); i++) {
			if (i != 0)
				function.getMacro().append(",");
			args.get(i).compileTo(function);
		}
		
		function.getMacro().append("]");
		function.popMacro();
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return args.stream().flatMap(arg -> arg.getSideEffects().stream()).toList();
	}
	
	@Override
	protected Type calcType() {
		return PrimitiveType.STRING;
	}
	
	@Override
	protected StringTag calcConstant() {
		if (args.isEmpty())
			return new StringTag(selector);
		
		if (!args.stream().allMatch(ValidSelectorArgNode::isConstant))
			return null;
		
		StringBuilder builder = new StringBuilder(selector);
		builder.append('[');
		
		for (int i = 0; i < args.size(); i++) {
			if (i != 0)
				builder.append(",");
			builder.append(args.get(i).getConstant());
		}
		
		builder.append(']');
		
		return new StringTag(builder.toString());
	}
	
}
