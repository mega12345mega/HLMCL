package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SequencedMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.StringAndExprCompressor;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.Path;
import com.luneruniverse.minecraft.hlmcl.path.PathInfo;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.StringTag;

public class DynamicPathExprNode extends PathExprNode {
	
	public enum PathElementConcatMode {
		NORMAL,
		RAW_WITH_PERIOD,
		RAW_WITHOUT_PERIOD;
		
		public static PathElementConcatMode of(boolean raw, boolean period) {
			if (!raw)
				return NORMAL;
			if (period)
				return RAW_WITH_PERIOD;
			return RAW_WITHOUT_PERIOD;
		}
	}
	
	private final SequencedMap<ExprNode, PathElementConcatMode> names;
	
	public DynamicPathExprNode(ParserRuleContext ctx, SequencedMap<ExprNode, PathElementConcatMode> names) {
		super(ctx);
		this.names = names;
		
		if (names.isEmpty())
			throw new IllegalArgumentException("names cannot be empty");
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		boolean valid = true;
		
		for (Map.Entry<ExprNode, PathElementConcatMode> entry : names.entrySet()) {
			ExprNode name = entry.getKey();
			PathElementConcatMode concatMode = entry.getValue();
			
			if (!name.validate(problems, function)) {
				valid = false;
				continue;
			}
			
			Type nameType = name.getType(function);
			
			if (nameType.isAny()) {
				problems.addProblem(name.getCtx(), "Type of path element is unknown");
				valid = false;
				continue;
			}
			
			PrimitiveType type = nameType.asPrimitive();
			
			if (concatMode == PathElementConcatMode.NORMAL) {
				if (!type.isLikeString() && !type.isLikeInt()) {
					problems.addProblem(name.getCtx(), "Not a string or int-like number: " + type.getTypeString());
					valid = false;
				}
			} else {
				if (!type.isLikeString()) {
					problems.addProblem(name.getCtx(), "Not a string: " + type.getTypeString());
					valid = false;
				}
			}
		}
		
		return valid;
	}
	
	@Override
	public DynamicPathExprNode simplifyNonConstant(FunctionOutput function) {
		SequencedMap<ExprNode, PathElementConcatMode> simplifiedNames = new LinkedHashMap<>();
		names.forEach((name, concatMode) -> simplifiedNames.put(name.simplify(function), concatMode));
		return new DynamicPathExprNode(getCtx(), simplifiedNames);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		StringAndExprCompressor compressor = new StringAndExprCompressor();
		
		for (Map.Entry<ExprNode, PathElementConcatMode> entry : names.entrySet()) {
			ExprNode name = entry.getKey();
			PathElementConcatMode concatMode = entry.getValue();
			
			if (name.getType(function).asPrimitive().isLikeString()) {
				boolean raw = (concatMode != PathElementConcatMode.NORMAL);
				boolean period = (concatMode != PathElementConcatMode.RAW_WITHOUT_PERIOD);
				
				if (period && !compressor.isEmpty())
					compressor.appendString(".");
				
				if (name.isConstant(function)) {
					StringTag valueTag = (StringTag) name.calcConstant(function);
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
				
				if (name.isConstant(function))
					compressor.appendString(Util.toMacroString(name.calcConstant(function)));
				else
					compressor.appendExpr(name);
				
				compressor.appendString("]");
			}
		}
		
		AtomicBoolean concat = new AtomicBoolean();
		compressor.forEach((string, expr) -> {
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
					if (expr.getType(function).asPrimitive().isLikeString())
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
	public boolean hasSideEffects() {
		return names.keySet().stream().anyMatch(ExprNode::hasSideEffects);
	}
	
	@Override
	public List<? extends SideEffectExprNode> getSideEffects() {
		return names.keySet().stream().flatMap(name -> name.getSideEffects().stream()).toList();
	}
	
	@Override
	public boolean isConstant(FunctionOutput function) {
		return names.keySet().stream().allMatch(name -> name.isConstant(function));
	}
	
	@Override
	public StringTag calcConstant(FunctionOutput function) {
		StringBuilder output = new StringBuilder();
		
		for (Map.Entry<ExprNode, PathElementConcatMode> entry : names.entrySet()) {
			ExprNode name = entry.getKey();
			PathElementConcatMode concatMode = entry.getValue();
			
			if (name.getType(function).asPrimitive().isLikeString()) {
				boolean raw = (concatMode != PathElementConcatMode.NORMAL);
				boolean period = (concatMode != PathElementConcatMode.RAW_WITHOUT_PERIOD);
				
				if (period && !output.isEmpty())
					output.append('.');
				
				StringTag valueTag = (StringTag) name.calcConstant(function);
				if (!raw && Path.requiresQuotesForName(valueTag.getValue()))
					output.append(Util.toSNBT(valueTag));
				else
					output.append(valueTag.getValue());
			} else {
				output.append('[');
				output.append(Util.toMacroString(name.calcConstant(function)));
				output.append(']');
			}
		}
		
		return new StringTag(output.toString());
	}
	
	@Override
	public Optional<String> calcVarName(FunctionOutput function) {
		SequencedMap<ExprNode, PathElementConcatMode> beginning = new LinkedHashMap<>();
		boolean missingMore = false;
		
		for (Map.Entry<ExprNode, PathElementConcatMode> entry : names.entrySet()) {
			if (beginning.isEmpty()) {
				if (!entry.getKey().isConstant(function))
					return Optional.empty();
				beginning.put(entry.getKey(), entry.getValue());
				continue;
			}
			
			if (entry.getValue() == PathElementConcatMode.RAW_WITHOUT_PERIOD) {
				if (!entry.getKey().isConstant(function)) {
					missingMore = true;
					break;
				}
				beginning.put(entry.getKey(), entry.getValue());
				continue;
			}
			
			break;
		}
		
		PathInfo pathInfo = PathInfo.forAlreadyValidated(function, new DynamicPathExprNode(getCtx(), beginning));
		
		if (pathInfo.varName() == null)
			return Optional.empty();
		
		if (missingMore && pathInfo.path().isOneElement())
			return Optional.empty();
		
		return Optional.of(pathInfo.varName());
	}
	
	@Override
	public String toString() {
		return "(path_expr" + names.entrySet().stream().map(entry -> entry.getKey() + " " + entry.getValue())
				.reduce("", (a, b) -> a + " " + b) + ")";
	}
	
}
