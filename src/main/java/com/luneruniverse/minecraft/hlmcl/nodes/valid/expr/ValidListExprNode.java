package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.ArrayList;
import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.AbstractListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ByteTag;
import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.nbt.LongTag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidListExprNode extends ValidExprNode<AbstractListTag> {
	
	private final PrimitiveType type;
	private final List<ValidExprNode<?>> entries;
	private final boolean inlineConstants;
	
	private ValidListExprNode(SyntaxNode<?> syntax, FunctionState state, PrimitiveType type, List<ValidExprNode<?>> entries, boolean inlineConstants) {
		if (!type.isLikeList())
			throw new IllegalArgumentException("Not list-like: " + type);
		
		super(syntax, state);
		this.type = type;
		this.entries = entries;
		this.inlineConstants = inlineConstants;
	}
	public ValidListExprNode(SyntaxNode<?> syntax, FunctionState state, PrimitiveType type, List<ValidExprNode<?>> entries) {
		this(syntax, state, type, entries, false);
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + "list_expr:" + type.getTypeString();
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, entries.stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	protected ValidListExprNode simplifyNonConstant() {
		return new ValidListExprNode(getSyntax(), getState(), type,
				entries.stream().<ValidExprNode<?>>map(ValidExprNode::simplify).toList(), true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		AbstractListTag output = (AbstractListTag) type.newDefaultTag();
		List<Integer> nonConstantIndices = new ArrayList<>();
		
		for (int i = 0; i < entries.size(); i++) {
			ValidExprNode<?> entry = entries.get(i);
			
			if (inlineConstants && entry.isConstant()) {
				output.add(entry.getConstant());
				
				for (ValidSideEffectExprNode<?> sideEffect : entry.getSideEffects()) {
					sideEffect.compileTo(function);
					function.printPopStack();
				}
			} else {
				output.add(switch (type) {
					case LIST -> new IntTag();
					case BLIST -> new ByteTag();
					case ILIST -> new IntTag();
					case LLIST -> new LongTag();
					default -> throw new AssertionError();
				});
				nonConstantIndices.add(i);
				
				entry.compileTo(function);
			}
		}
		
		function.println("data modify storage hlmcl:data stack append value " + output);
		
		for (int nonConstantIndex : nonConstantIndices.reversed()) {
			function.println("data modify storage hlmcl:data stack[-1][" + nonConstantIndex + "] set from storage hlmcl:data stack[-2]");
			function.println("data remove storage hlmcl:data stack[-2]");
		}
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return entries.stream().flatMap(entry -> entry.getSideEffects().stream()).toList();
	}
	
	@Override
	protected Type calcType() {
		return type;
	}
	
	@Override
	protected AbstractListTag calcConstant() {
		if (!entries.stream().allMatch(ValidExprNode::isConstant))
			return null;
		
		AbstractListTag output = (AbstractListTag) type.newDefaultTag();
		entries.forEach(entry -> output.add(entry.getConstant()));
		return output;
	}
	
}
