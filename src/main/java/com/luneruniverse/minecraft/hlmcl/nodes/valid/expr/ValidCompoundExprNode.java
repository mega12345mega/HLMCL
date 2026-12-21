package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.CompoundKeyPathElement;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidCompoundExprNode extends ValidExprNode<CompoundTag> {
	
	private final SequencedMap<ValidExprNode<?>, ValidExprNode<?>> entries;
	private final boolean inlineConstants;
	
	private ValidCompoundExprNode(SyntaxNode<?> syntax, FunctionState state, SequencedMap<ValidExprNode<?>, ValidExprNode<?>> entries, boolean inlineConstants) {
		super(syntax, state);
		this.entries = entries;
		this.inlineConstants = inlineConstants;
	}
	public ValidCompoundExprNode(SyntaxNode<?> syntax, FunctionState state, SequencedMap<ValidExprNode<?>, ValidExprNode<?>> entries) {
		this(syntax, state, entries, false);
	}
	
	@Override
	public Tree toTree() {
		Tree.Builder builder = Tree.builder("compound_expr");
		
		builder.attr("inline_constants", inlineConstants);
		
		int i = 0;
		for (Map.Entry<ValidExprNode<?>, ValidExprNode<?>> entry : entries.entrySet()) {
			builder.child("key#" + i, entry.getKey());
			builder.child("value#" + i, entry.getValue());
			i++;
		}
		
		return builder.build();
	}
	
	@Override
	protected ValidCompoundExprNode simplifyNonConstant() {
		SequencedMap<ValidExprNode<?>, ValidExprNode<?>> simplifiedEntries = new LinkedHashMap<>();
		entries.forEach((key, value) -> simplifiedEntries.put(key.simplify(), value.simplify()));
		return new ValidCompoundExprNode(getSyntax(), getState(), simplifiedEntries, true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		CompoundTag output = new CompoundTag();
		SequencedMap<ValidExprNode<?>, ValidExprNode<?>> nonConstantEntries = new LinkedHashMap<>();
		Map<ValidExprNode<?>, CompoundTag> followingConstantEntries = new HashMap<>();
		int stackIndex = -1;
		
		for (Map.Entry<ValidExprNode<?>, ValidExprNode<?>> entry : entries.entrySet()) {
			ValidExprNode<?> key = entry.getKey();
			ValidExprNode<?> value = entry.getValue();
			
			if (inlineConstants && value.isConstant()) {
				for (ValidSideEffectExprNode<?> sideEffect : value.getSideEffects()) {
					sideEffect.compileTo(function);
					function.printPopStack();
				}
			} else {
				value.compileTo(function);
				stackIndex--;
			}
			
			if (inlineConstants && key.isConstant()) {
				for (ValidSideEffectExprNode<?> sideEffect : key.getSideEffects()) {
					sideEffect.compileTo(function);
					function.printPopStack();
				}
			} else {
				key.compileTo(function);
				stackIndex--;
			}
			
			if (inlineConstants && key.isConstant() && value.isConstant()) {
				CompoundTag lastConstantEntries;
				if (nonConstantEntries.isEmpty()) {
					lastConstantEntries = output;
				} else {
					lastConstantEntries = followingConstantEntries.computeIfAbsent(
							nonConstantEntries.lastEntry().getKey(), key2 -> new CompoundTag());
				}
				
				String keyConstant = key.getConstant().asStringTag().getValue();
				
				output.remove(keyConstant);
				followingConstantEntries.values().forEach(following -> following.remove(keyConstant));
				
				lastConstantEntries.set(keyConstant, value.getConstant());
			} else {
				nonConstantEntries.put(key, value);
			}
		}
		
		function.println("data modify storage hlmcl:data stack append value " + output);
		
		for (Map.Entry<ValidExprNode<?>, ValidExprNode<?>> entry : nonConstantEntries.entrySet()) {
			ValidExprNode<?> key = entry.getKey();
			ValidExprNode<?> value = entry.getValue();
			
			if (inlineConstants && key.isConstant()) {
				String keyConstant = key.getConstant().asStringTag().getValue();
				function.println("data modify storage hlmcl:data stack[-1]." + (CompoundKeyPathElement.requiresQuotesForName(keyConstant) ? StringTag.quote(keyConstant) : keyConstant) + " set from storage hlmcl:data stack[" + stackIndex + "]");
				function.println("data remove storage hlmcl:data stack[" + stackIndex + "]");
				stackIndex++;
			} else if (inlineConstants && value.isConstant()) {
				function.println("data modify storage hlmcl:data temp.1 set value " + value.getConstant());
				function.printInternalFunction("stack/set_compound_entry", Integer.toString(stackIndex));
				function.println("data remove storage hlmcl:data stack[" + stackIndex + "]");
				stackIndex++;
			} else {
				function.println("data modify storage hlmcl:data temp.1 set from storage hlmcl:data stack[" + stackIndex + "]");
				function.println("data remove storage hlmcl:data stack[" + stackIndex + "]");
				stackIndex++;
				function.printInternalFunction("stack/set_compound_entry", Integer.toString(stackIndex));
				function.println("data remove storage hlmcl:data stack[" + stackIndex + "]");
				stackIndex++;
			}
			
			CompoundTag following = followingConstantEntries.get(key);
			if (following != null)
				function.println("data modify storage hlmcl:data stack[-1] merge value " + following);
		}
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return entries.entrySet().stream().flatMap(entry -> Stream.concat(
				entry.getValue().getSideEffects().stream(), entry.getKey().getSideEffects().stream())).toList();
	}
	
	@Override
	protected Type calcType() {
		return PrimitiveType.COMPOUND;
	}
	
	@Override
	protected CompoundTag calcConstant() {
		if (!entries.entrySet().stream().allMatch(entry -> entry.getKey().isConstant() && entry.getValue().isConstant()))
			return null;
		
		CompoundTag output = new CompoundTag();
		entries.forEach((key, value) -> output.set(key.getConstant().asStringTag().getValue(), value.getConstant()));
		return output;
	}
	
}
