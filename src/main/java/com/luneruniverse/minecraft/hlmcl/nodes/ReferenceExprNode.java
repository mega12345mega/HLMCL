package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;
import java.util.Optional;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.output.LocalVarOutput;
import com.luneruniverse.minecraft.hlmcl.path.CompoundKeyPathElement;
import com.luneruniverse.minecraft.hlmcl.path.Path;
import com.luneruniverse.minecraft.hlmcl.path.PathElement;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.IntTag;
import io.github.ensgijs.nbt.tag.StringTag;
import io.github.ensgijs.nbt.tag.Tag;

public class ReferenceExprNode extends ExprNode {
	
	private static class ConstantPath extends ReferenceExprNode {
		
		public ConstantPath(ParserRuleContext ctx, ExprNode path) {
			super(ctx, path);
		}
		
		@Override
		public void compileTo(FunctionOutput function) {
			String valueStr = ((StringTag) path.calcConstant(function)).getValue();
			boolean safe = Path.parse(valueStr).filter(value -> {
				if (!value.isLiteral())
					return false;
				if (value.isOneElement())
					return true;
				LocalVarOutput var = function.getLocalVar(((CompoundKeyPathElement) value.getFirstElement()).getKey());
				if (!var.hasKnownValue())
					return false;
				return value.next().get(var.getKnownValue()).isPresent();
			}).isPresent();
			
			if (!safe)
				function.println("data modify storage hlmcl:data stack append value 0");
			function.println("data modify storage hlmcl:data " + (safe ? "stack append" : "stack[-1] set") + " from storage hlmcl:data localvars." + valueStr);
		}
		
		@Override
		public String toString() {
			return "(constant_path_reference_expr " + path + ")";
		}
		
	}
	
	protected final ExprNode path;
	
	public ReferenceExprNode(ParserRuleContext ctx, ExprNode path) {
		super(ctx);
		this.path = path;
	}
	public ReferenceExprNode(ParserRuleContext ctx, String path) {
		this(ctx, new LiteralExprNode(ctx, PrimitiveType.STRING, new StringTag(path)));
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		if (!path.validate(problems, function))
			return false;
		
		Type pathType = path.getType(function);
		
		if (pathType.isAny()) {
			problems.addProblem(getCtx(), "Type of path is unknown");
			return false;
		}
		
		if (!pathType.asPrimitive().isLikeString()) {
			problems.addProblem(getCtx(), "Not type 'string': " + pathType.getTypeString());
			return false;
		}
		
		if (!path.isConstant(function))
			return true;
		
		Optional<Path> valueOptional = Path.parse(((StringTag) path.calcConstant(function)).getValue());
		if (valueOptional.isEmpty())
			return true;
		Path value = valueOptional.get();
		
		if (!value.isForCompound()) {
			problems.addProblem(getCtx(), "Path must start with a compound tag name");
			return false;
		}
		
		PathElement nameElement = value.getFirstElement();
		
		if (!nameElement.isLiteral())
			return true;
		
		String name = ((CompoundKeyPathElement) nameElement).getKey();
		
		if (!function.hasLocalVar(name)) {
			problems.addProblem(getCtx(), "Variable is not defined: " + name);
			return false;
		}
		
		if (value.isOneElement())
			return true;
		
		Type varType = function.getLocalVar(name).getType();
		
		if (varType.isAny()) {
			problems.addProblem(getCtx(), "Type of variable '" + name + "' is unknown");
			return false;
		}
		
		Path afterName = value.next();
		
		if (afterName.isForList()) {
			if (!varType.asPrimitive().isLikeList()) {
				problems.addProblem(getCtx(), "Type of variable '" + name + "' is not list-like: " + varType.getTypeString());
				return false;
			}
		} else {
			if (!varType.asPrimitive().isLikeCompound()) {
				problems.addProblem(getCtx(), "Type of variable '" + name + "' is not compound: " + varType.getTypeString());
				return false;
			}
		}
		
		return true;
	}
	
	@Override
	public ReferenceExprNode simplifyNonConstant(FunctionOutput function) {
		ExprNode simplifiedPath = path.simplify(function);
		if (simplifiedPath.isConstant(function))
			return new ConstantPath(getCtx(), simplifiedPath);
		return new ReferenceExprNode(getCtx(), simplifiedPath);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		path.compileTo(function);
		function.printInternalFunction("stack/get_localvar");
	}
	
	@Override
	public boolean hasSideEffects() {
		return path.hasSideEffects();
	}
	
	@Override
	public List<? extends SideEffectExprNode> getSideEffects() {
		return path.getSideEffects();
	}
	
	@Override
	public Type getType(FunctionOutput function) {
		Type pathType = path.getType(function);
		if (pathType.isAny() || !pathType.asPrimitive().isLikeString() || !path.isConstant(function))
			return AnyType.INSTANCE;
		
		Optional<Path> valueOptional = Path.parse(((StringTag) path.calcConstant(function)).getValue());
		if (valueOptional.isEmpty())
			return AnyType.INSTANCE;
		Path value = valueOptional.get();
		
		if (!value.isForCompound())
			return AnyType.INSTANCE;
		
		PathElement nameElement = value.getFirstElement();
		
		if (!nameElement.isLiteral())
			return AnyType.INSTANCE;
		
		String name = ((CompoundKeyPathElement) nameElement).getKey();
		
		if (!function.hasLocalVar(name))
			return AnyType.INSTANCE;
		
		Type varType = function.getLocalVar(name).getType();
		
		if (value.isOneElement())
			return varType;
		
		if (varType.isAny())
			return AnyType.INSTANCE;
		
		Path afterName = value.next();
		PrimitiveType varPrimitiveType = varType.asPrimitive();
		
		if (afterName.isForList() && varPrimitiveType.isLikeList()) {
			return switch (varPrimitiveType) {
				case LIST -> AnyType.INSTANCE;
				case BLIST -> PrimitiveType.BYTE;
				case ILIST -> PrimitiveType.INT;
				case LLIST -> PrimitiveType.LONG;
				default -> throw new AssertionError();
			};
		}
		
		return AnyType.INSTANCE;
	}
	
	@Override
	public boolean isConstant(FunctionOutput function) {
		if (!path.isConstant(function))
			return false;
		
		Optional<Path> valueOptional = Path.parse(((StringTag) path.calcConstant(function)).getValue());
		if (valueOptional.isEmpty())
			return false;
		Path value = valueOptional.get();
		
		return value.isLiteral() && function.getLocalVar(((CompoundKeyPathElement) value.getFirstElement()).getKey()).hasKnownValue();
	}
	
	@Override
	public Tag<?> calcConstant(FunctionOutput function) {
		Path value = Path.parse(((StringTag) path.calcConstant(function)).getValue()).orElseThrow(AssertionError::new);
		Tag<?> varValue = function.getLocalVar(((CompoundKeyPathElement) value.getFirstElement()).getKey()).getKnownValue();
		
		if (value.isOneElement())
			return varValue;
		
		return value.next().get(varValue).orElseGet(IntTag::new);
	}
	
	@Override
	public String toString() {
		return "(reference_expr " + path + ")";
	}
	
}
