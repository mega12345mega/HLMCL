package com.luneruniverse.minecraft.hlmcl.nodes;

import com.luneruniverse.minecraft.hlmcl.Identifier;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public enum SelectorArgValueType {
	INTEGER,
	FLOAT,
	DOUBLE,
	UNQUOTED_STRING,
	STRING,
	IDENTIFIER,
	COMPOUND;
	
	public static SelectorArgValueType forName(String name) {
		return switch (name) {
			case "x" -> DOUBLE;
			case "y" -> DOUBLE;
			case "z" -> DOUBLE;
			case "distance" -> DOUBLE;
			case "dx" -> DOUBLE;
			case "dy" -> DOUBLE;
			case "dz" -> DOUBLE;
			case "tag" -> UNQUOTED_STRING;
			case "team" -> UNQUOTED_STRING;
			case "limit" -> INTEGER;
			case "sort" -> UNQUOTED_STRING;
			case "level" -> INTEGER;
			case "gamemode" -> UNQUOTED_STRING;
			case "name" -> STRING;
			case "x_rotation" -> FLOAT;
			case "y_rotation" -> FLOAT;
			case "type" -> IDENTIFIER;
			case "nbt" -> COMPOUND;
			case "predicate" -> IDENTIFIER;
			default -> throw new IllegalArgumentException("Unknown name: " + name);
		};
	}
	
	public static boolean validate(ProblemList problems, String name, ValidExprNode<?> value) {
		switch (forName(name)) {
			case INTEGER -> {
				if (value.getType().isAny() || !value.getType().asPrimitive().isLikeInt()) {
					problems.addError(value.getSyntax().getCtx(), "Not an int-like type: " + value.getType().getTypeString());
					return false;
				}
			}
			case FLOAT, DOUBLE -> {
				if (value.getType().isAny() || !value.getType().asPrimitive().isNumber()) {
					problems.addError(value.getSyntax().getCtx(), "Not a number type: " + value.getType().getTypeString());
					return false;
				}
			}
			case UNQUOTED_STRING -> {
				if (value.getType().isAny() || value.getType().asPrimitive() != PrimitiveType.STRING) {
					problems.addError(value.getSyntax().getCtx(), "Not a string: " + value.getType().getTypeString());
					return false;
				}
				
				if (value.isConstant()) {
					String constant = value.getConstant().asStringTag().getValue();
					if (StringTag.isQuoteRequired(constant)) {
						problems.addError(value.getSyntax().getCtx(), "'" + name + "' requires the value to be an unquoted string, but this requires quotes: " + constant);
						return false;
					}
				}
			}
			case STRING -> {
				if (value.getType().isAny() || value.getType().asPrimitive() != PrimitiveType.STRING) {
					problems.addError(value.getSyntax().getCtx(), "Not a string: " + value.getType().getTypeString());
					return false;
				}
			}
			case IDENTIFIER -> {
				if (value.getType().isAny() || value.getType().asPrimitive() != PrimitiveType.STRING) {
					problems.addError(value.getSyntax().getCtx(), "Not a string: " + value.getType().getTypeString());
					return false;
				}
				
				if (value.isConstant()) {
					String constant = value.getConstant().asStringTag().getValue();
					if (!Identifier.isCharsAllowed(constant)) {
						problems.addError(value.getSyntax().getCtx(), "'" + name + "' requires the value to be an identifier, but this has characters not allowed in identifiers: " + constant);
						return false;
					}
				}
			}
			case COMPOUND -> {
				if (value.getType().isAny() || value.getType().asPrimitive() != PrimitiveType.COMPOUND) {
					problems.addError(value.getSyntax().getCtx(), "Not a compound: " + value.getType().getTypeString());
					return false;
				}
			}
		}
		return true;
	}
}
