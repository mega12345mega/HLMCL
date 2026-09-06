package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.RuleContext;

import com.luneruniverse.minecraft.hlmcl.MCFFile;
import com.luneruniverse.minecraft.hlmcl.PrimitiveType;

public abstract class ExprNode extends Node {
	
	public ExprNode(RuleContext context) {
		super(context);
	}
	
	public abstract PrimitiveType getType();
	
	public abstract void compileTo(MCFFile file);
	
}
