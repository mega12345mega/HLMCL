package com.luneruniverse.minecraft.hlmcl.path;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class PathUtils {
	
	public static boolean validate(ProblemList problems, ParserRuleContext ctx, String rootName, Type rootType, ValidExprNode<?> filter, ValidPathElementNode<?> path) {
		if (filter != null) {
			if (filter.getType().isAny() || filter.getType().asPrimitive() != PrimitiveType.COMPOUND) {
				problems.addError(filter.getSyntax().getCtx(), "Not a compound: " + filter.getType().getTypeString());
				return false;
			}
			
			if (!PrimitiveType.COMPOUND.isRelatedTo(rootType)) {
				problems.addError(ctx, "Type of " + rootName + " ('" + rootType.getTypeString() + "') is unrelated to 'compound', but there is a filter");
				return false;
			}
		}
		
		if (path != null) {
			switch (path.getTarget()) {
				case LIST -> {
					if (!PrimitiveType.LIST.isRelatedTo(rootType)
							&& !PrimitiveType.BLIST.isRelatedTo(rootType)
							&& !PrimitiveType.ILIST.isRelatedTo(rootType)
							&& !PrimitiveType.LLIST.isRelatedTo(rootType)) {
						problems.addError(ctx, "Type of " + rootName + " ('" + rootType.getTypeString() + "') is unrelated to 'list', 'blist', 'ilist', and 'llist', but it is followed by a list-targeting path element");
						return false;
					}
					
					if (PrimitiveType.BLIST.isSuperSetOf(rootType)
							|| PrimitiveType.ILIST.isSuperSetOf(rootType)
							|| PrimitiveType.LLIST.isSuperSetOf(rootType)) {
						if (!path.isValidArrayPath()) {
							problems.addError(ctx, "Type of " + rootName + " is '" + rootType.getTypeString() + "', but it is not followed by exactly [<index>] or []");
							return false;
						}
					}
				}
				case COMPOUND -> {
					if (!PrimitiveType.COMPOUND.isRelatedTo(rootType)) {
						problems.addError(ctx, "Type of " + rootName + " ('" + rootType.getTypeString() + "') is unrelated to 'compound', but it is followed by a compound-targeting path element");
						return false;
					}
				}
			}
		}
		
		return true;
	}
	
	public static Type getEndType(Type rootType, ValidExprNode<?> filter, ValidPathElementNode<?> path) {
		if (filter == null && path == null)
			return rootType;
		
		if (path == null)
			return PrimitiveType.COMPOUND;
		
		if (PrimitiveType.BLIST.isSuperSetOf(rootType))
			return PrimitiveType.BYTE;
		
		if (PrimitiveType.ILIST.isSuperSetOf(rootType))
			return PrimitiveType.INT;
		
		if (PrimitiveType.LLIST.isSuperSetOf(rootType))
			return PrimitiveType.LONG;
		
		return AnyType.INSTANCE;
	}
	
	public static Tag getDefaultEndValue(Type rootType, ValidExprNode<?> filter, ValidPathElementNode<?> path) {
		Type endType = getEndType(rootType, filter, path);
		
		if (endType.isAny())
			return new IntTag();
		
		return endType.asPrimitive().newDefaultTag();
	}
	
}
