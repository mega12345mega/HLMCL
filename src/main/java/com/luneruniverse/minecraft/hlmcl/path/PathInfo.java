package com.luneruniverse.minecraft.hlmcl.path;

import java.util.Optional;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.nodes.ExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.StringTag;

public record PathInfo(boolean valid, Path path, String varName, Type varType, Type endType) {
	
	public static final PathInfo INVALID_AND_NO_INFO = new PathInfo(false, null, null, null, null);
	public static final PathInfo VALID_AND_NO_INFO = new PathInfo(true, null, null, null, null);
	
	public static PathInfo validate(ProblemList problems, FunctionOutput function, ExprNode expr) {
		ParserRuleContext ctx = expr.getCtx();
		
		if (!expr.validate(problems, function))
			return INVALID_AND_NO_INFO;
		
		Type pathType = expr.getType(function);
		
		if (pathType.isAny()) {
			problems.addProblem(ctx, "Type of path is unknown");
			return INVALID_AND_NO_INFO;
		}
		
		if (!pathType.asPrimitive().isLikeString()) {
			problems.addProblem(ctx, "Not type 'string': " + pathType.getTypeString());
			return INVALID_AND_NO_INFO;
		}
		
		if (!expr.isConstant(function))
			return VALID_AND_NO_INFO;
		
		Optional<Path> pathOptional = Path.parse(((StringTag) expr.calcConstant(function)).getValue());
		if (pathOptional.isEmpty())
			return VALID_AND_NO_INFO;
		Path path = pathOptional.get();
		
		if (!path.isForCompound()) {
			problems.addProblem(ctx, "Path must start with a compound tag name or compound filter");
			return new PathInfo(false, path, null, null, null);
		}
		
		PathElement nameElement = path.getFirstElement();
		
		if (!nameElement.isLiteral())
			return new PathInfo(true, path, null, null, null);
		
		String name = ((CompoundKeyPathElement) nameElement).getKey();
		
		if (!function.hasLocalVar(name)) {
			problems.addProblem(ctx, "Variable is not defined: " + name);
			return new PathInfo(false, path, name, null, null);
		}
		
		Type varType = function.getLocalVar(name).getType();
		
		if (path.isOneElement())
			return new PathInfo(true, path, name, varType, varType);
		
		if (varType.isAny()) {
			problems.addProblem(ctx, "Type of variable '" + name + "' is unknown");
			return new PathInfo(false, path, name, varType, null);
		}
		
		Path afterName = path.next();
		PrimitiveType varPrimitiveType = varType.asPrimitive();
		Type endType = null;
		
		if (afterName.isForList()) {
			if (!varPrimitiveType.isLikeList()) {
				problems.addProblem(ctx, "Type of variable '" + name + "' is not list-like: " + varType.getTypeString());
				return new PathInfo(false, path, name, varType, null);
			}
			
			if (varPrimitiveType != PrimitiveType.LIST) {
				if (!afterName.isOneElement()) {
					problems.addProblem(ctx, "List element type of variable '" + name + "' is never complex: " + varType.getTypeString());
					return new PathInfo(false, path, name, varType, null);
				}
				
				endType = switch (varPrimitiveType) {
					case BLIST -> PrimitiveType.BYTE;
					case ILIST -> PrimitiveType.INT;
					case LLIST -> PrimitiveType.LONG;
					default -> throw new AssertionError();
				};
			}
		} else {
			if (!varPrimitiveType.isLikeCompound()) {
				problems.addProblem(ctx, "Type of variable '" + name + "' is not compound: " + varType.getTypeString());
				return new PathInfo(false, path, name, varType, null);
			}
		}
		
		return new PathInfo(true, path, name, varType, endType);
	}
	
	public static PathInfo forAlreadyValidated(FunctionOutput function, ExprNode expr) {
		if (!expr.isConstant(function))
			return VALID_AND_NO_INFO;
		
		Optional<Path> pathOptional = Path.parse(((StringTag) expr.calcConstant(function)).getValue());
		if (pathOptional.isEmpty())
			return VALID_AND_NO_INFO;
		Path path = pathOptional.get();
		
		PathElement nameElement = path.getFirstElement();
		
		if (!nameElement.isLiteral())
			return new PathInfo(true, path, null, null, null);
		
		String name = ((CompoundKeyPathElement) nameElement).getKey();
		Type varType = function.getLocalVar(name).getType();
		
		if (path.isOneElement())
			return new PathInfo(true, path, name, varType, varType);
		
		Path afterName = path.next();
		PrimitiveType varPrimitiveType = varType.asPrimitive();
		Type endType = null;
		
		if (afterName.isForList()) {
			if (varPrimitiveType != PrimitiveType.LIST) {
				endType = switch (varPrimitiveType) {
					case BLIST -> PrimitiveType.BYTE;
					case ILIST -> PrimitiveType.INT;
					case LLIST -> PrimitiveType.LONG;
					default -> throw new AssertionError();
				};
			}
		}
		
		return new PathInfo(true, path, name, varType, endType);
	}
	
	public Type endTypeOrAny() {
		return endType == null ? AnyType.INSTANCE : endType;
	}
	
}
