package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;
import java.util.concurrent.atomic.AtomicBoolean;

import com.luneruniverse.minecraft.hlmcl.StringAndExprCompressor;
import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nodes.PathElementConcatMode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.Path;
import com.luneruniverse.minecraft.hlmcl.path.PathInfo;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

import io.github.ensgijs.nbt.tag.StringTag;

public class ValidDynamicPathExprNode extends ValidPathExprNode {
	
	private final SequencedMap<ValidExprNode<?>, PathElementConcatMode> names;
	private final boolean inlineConstants;
	
	private ValidDynamicPathExprNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state, SequencedMap<ValidExprNode<?>, PathElementConcatMode> names, boolean inlineConstants) {
		super(syntax, state);
		this.names = names;
		this.inlineConstants = inlineConstants;
	}
	public ValidDynamicPathExprNode(SyntaxNode<?> syntax, Pointer<LocalVarState> state, SequencedMap<ValidExprNode<?>, PathElementConcatMode> names) {
		this(syntax, state, names, false);
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + "dynamic_path_expr";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, names.keySet().stream().map(ValidNode::toTree).toList());
	}
	
	@Override
	protected ValidDynamicPathExprNode simplifyNonConstant() {
		SequencedMap<ValidExprNode<?>, PathElementConcatMode> simplifiedNames = new LinkedHashMap<>();
		names.forEach((name, concatMode) -> simplifiedNames.put(name.simplify(), concatMode));
		return new ValidDynamicPathExprNode(getSyntax(), getState(), simplifiedNames, true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		StringAndExprCompressor compressor = new StringAndExprCompressor();
		
		for (Map.Entry<ValidExprNode<?>, PathElementConcatMode> entry : names.entrySet()) {
			ValidExprNode<?> name = entry.getKey();
			PathElementConcatMode concatMode = entry.getValue();
			
			if (name.getType().asPrimitive().isLikeString()) {
				boolean raw = (concatMode != PathElementConcatMode.NORMAL);
				boolean period = (concatMode != PathElementConcatMode.RAW_WITHOUT_PERIOD);
				
				if (period && !compressor.isEmpty())
					compressor.appendString(".");
				
				if (inlineConstants && name.isConstant()) {
					compressor.appendSideEffects(name.getSideEffects());
					StringTag valueTag = (StringTag) name.getConstant();
					if (!raw && Path.requiresQuotesForName(valueTag.getValue()))
						compressor.appendString(Util.toSNBT(valueTag));
					else
						compressor.appendString(valueTag.getValue());
				} else {
					if (raw) {
						compressor.appendExpr(name);
					} else {
						compressor.appendString("\"");
						compressor.appendExpr(name);
						compressor.appendString("\"");
					}
				}
			} else {
				compressor.appendString("[");
				
				if (inlineConstants && name.isConstant()) {
					compressor.appendSideEffects(name.getSideEffects());
					compressor.appendString(Util.toMacroString(name.getConstant()));
				} else {
					compressor.appendExpr(name);
				}
				
				compressor.appendString("]");
			}
		}
		
		AtomicBoolean concat = new AtomicBoolean();
		compressor.forEach((string, sideEffects, expr) -> {
			if (sideEffects != null) {
				for (ValidSideEffectExprNode<?> sideEffect : sideEffects) {
					sideEffect.compileTo(function);
					function.printPopStack();
				}
				return;
			}
			
			if (string != null) {
				function.println("data modify storage hlmcl:data stack append value " + Util.toSNBT(new StringTag(string)));
			} else {
				expr.compileTo(function);
				if (names.get(expr) == PathElementConcatMode.NORMAL)
					function.printInternalFunction("stack/escape");
			}
			
			if (concat.getPlain()) {
				if (string != null) {
					function.printInternalFunction("stack/concat");
				} else {
					if (expr.getType().asPrimitive().isLikeString())
						function.printInternalFunction("stack/concat");
					else
						function.printInternalFunction("stack/concat_string_number");
				}
			} else {
				concat.setPlain(true);
			}
		});
	}
	
	@Override
	public List<? extends ValidSideEffectExprNode<?>> getSideEffects() {
		return names.keySet().stream().flatMap(name -> name.getSideEffects().stream()).toList();
	}
	
	@Override
	protected StringTag calcConstant(Pointer<LocalVarState> state) {
		if (!names.keySet().stream().allMatch(name -> name.isConstant()))
			return null;
		
		StringBuilder output = new StringBuilder();
		
		for (Map.Entry<ValidExprNode<?>, PathElementConcatMode> entry : names.entrySet()) {
			ValidExprNode<?> name = entry.getKey();
			PathElementConcatMode concatMode = entry.getValue();
			
			if (name.getType().asPrimitive().isLikeString()) {
				boolean raw = (concatMode != PathElementConcatMode.NORMAL);
				boolean period = (concatMode != PathElementConcatMode.RAW_WITHOUT_PERIOD);
				
				if (period && !output.isEmpty())
					output.append('.');
				
				StringTag valueTag = (StringTag) name.getConstant();
				if (!raw && Path.requiresQuotesForName(valueTag.getValue()))
					output.append(Util.toSNBT(valueTag));
				else
					output.append(valueTag.getValue());
			} else {
				output.append('[');
				output.append(Util.toMacroString(name.getConstant()));
				output.append(']');
			}
		}
		
		return new StringTag(output.toString());
	}
	
	@Override
	protected String calcConstantVarName(Pointer<LocalVarState> state) {
		SequencedMap<ValidExprNode<?>, PathElementConcatMode> beginning = new LinkedHashMap<>();
		boolean missingMore = false;
		
		for (Map.Entry<ValidExprNode<?>, PathElementConcatMode> entry : names.entrySet()) {
			if (beginning.isEmpty()) {
				if (!entry.getKey().isConstant())
					return null;
				beginning.put(entry.getKey(), entry.getValue());
				continue;
			}
			
			if (entry.getValue() == PathElementConcatMode.RAW_WITHOUT_PERIOD) {
				if (!entry.getKey().isConstant()) {
					missingMore = true;
					break;
				}
				beginning.put(entry.getKey(), entry.getValue());
				continue;
			}
			
			break;
		}
		
		PathInfo pathInfo = PathInfo.forAlreadyValidated(new ValidDynamicPathExprNode(getSyntax(), getState(), beginning));
		
		if (pathInfo.varName() == null)
			return null;
		
		if (missingMore && pathInfo.path().isOneElement())
			return null;
		
		return pathInfo.varName();
	}
	
}
