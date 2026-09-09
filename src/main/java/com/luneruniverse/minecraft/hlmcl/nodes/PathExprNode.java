package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.StringAndExprCompressor;
import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.StringTag;

public class PathExprNode extends ExprNode {
	
	private static final Pattern NAME_REQUIRES_QUOTES = Pattern.compile("[ \"'\\[\\].{}]");
	
	private final List<ExprNode> names;
	
	public PathExprNode(ParserRuleContext ctx, List<ExprNode> names) {
		super(ctx);
		this.names = names;
		
		if (names.isEmpty())
			throw new IllegalArgumentException("names cannot be empty");
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		boolean valid = true;
		
		for (ExprNode name : names) {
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
			
			if (!type.isLikeString() && !type.isLikeInt()) {
				problems.addProblem(name.getCtx(), "Not a string or int-like number: " + type.getTypeString());
				valid = false;
			}
		}
		
		return valid;
	}
	
	@Override
	public PathExprNode simplifyNonConstant(FunctionOutput function) {
		return new PathExprNode(getCtx(), names.stream().map(name -> name.simplify(function)).toList());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		StringAndExprCompressor compressor = new StringAndExprCompressor();
		
		for (ExprNode name : names) {
			if (name.getType(function).asPrimitive().isLikeString()) {
				if (!compressor.isEmpty())
					compressor.appendString(".");
				
				if (name.isConstant(function)) {
					StringTag valueTag = (StringTag) name.calcConstant(function);
					if (NAME_REQUIRES_QUOTES.matcher(valueTag.getValue()).find())
						compressor.appendString(Util.toSNBT(valueTag));
					else
						compressor.appendString(valueTag.getValue());
				} else {
					compressor.appendExpr(name);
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
			if (string != null)
				function.println("data modify storage hlmcl:data stack append value " + Util.toSNBT(new StringTag(string)));
			else
				expr.compileTo(function);
			
			if (concat.getPlain()) {
				if (string != null) {
					function.printInternalFunction("stack/concat");
				} else {
					if (expr.getType(function).asPrimitive().isLikeString()) {
						function.printInternalFunction("stack/escape");
						function.printInternalFunction("stack/concat");
					} else {
						function.printInternalFunction("stack/concat_string_number");
					}
				}
			} else {
				concat.setPlain(true);
			}
		});
	}
	
	@Override
	public boolean hasSideEffects() {
		return names.stream().anyMatch(ExprNode::hasSideEffects);
	}
	
	@Override
	public List<? extends SideEffectExprNode> getSideEffects() {
		return names.stream().flatMap(name -> name.getSideEffects().stream()).toList();
	}
	
	@Override
	public PrimitiveType getType(FunctionOutput function) {
		return PrimitiveType.STRING;
	}
	
	@Override
	public boolean isConstant(FunctionOutput function) {
		return names.stream().allMatch(name -> name.isConstant(function));
	}
	
	@Override
	public StringTag calcConstant(FunctionOutput function) {
		StringBuilder output = new StringBuilder();
		
		for (ExprNode name : names) {
			if (name.getType(function).asPrimitive().isLikeString()) {
				if (!output.isEmpty())
					output.append('.');
				
				StringTag valueTag = (StringTag) name.calcConstant(function);
				if (NAME_REQUIRES_QUOTES.matcher(valueTag.getValue()).find())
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
	public String toString() {
		return "(path_expr" + names.stream().map(ExprNode::toString).reduce("", (a, b) -> a + " " + b) + ")";
	}
	
}
