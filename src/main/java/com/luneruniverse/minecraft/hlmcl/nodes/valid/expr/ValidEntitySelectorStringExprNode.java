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
	public ValidEntitySelectorStringExprNode simplify() {
		// Continue to allow ValidEntitySelectorNode to inline the macro so NBT can be minimized
		return simplifyNonConstant();
	}
	@Override
	protected ValidEntitySelectorStringExprNode simplifyNonConstant() {
		return new ValidEntitySelectorStringExprNode(getSyntax(), getState(), selector, args.stream().map(ValidSelectorArgNode::simplify).toList());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.pushStringMacro(true);
		compileToInlineMacro(function);
		function.popMacro();
	}
	
	public void compileToInlineMacro(FunctionOutput function) {
		function.getMacro().append(selector);
		
		if (!args.isEmpty())
			function.getMacro().append("[");
		
		for (int i = 0; i < args.size(); i++) {
			if (i != 0)
				function.getMacro().append(",");
			args.get(i).compileTo(function);
		}
		
		if (!args.isEmpty())
			function.getMacro().append("]");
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
		
		if (!args.stream().allMatch(arg -> arg.isConstant(true)))
			return null;
		
		StringBuilder builder = new StringBuilder(selector);
		builder.append('[');
		
		for (int i = 0; i < args.size(); i++) {
			if (i != 0)
				builder.append(",");
			builder.append(args.get(i).getConstant(true));
		}
		
		builder.append(']');
		
		return new StringTag(builder.toString());
	}
	
	public boolean mayHaveLimit1() {
		boolean may = false;
		
		for (ValidSelectorArgNode arg : args) {
			switch (arg.getEntityLimit()) {
				case SET_1 -> {return true;}
				case SET_NOT_1 -> {return false;}
				case MAY_SET -> may = true;
				case NO_SET -> {}
			}
		}
		
		if (may)
			return true;
		
		if (List.of("@n", "@p", "@r", "@s").contains(selector))
			return true;
		
		return false;
	}
	
}
