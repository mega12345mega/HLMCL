package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.Optional;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.MCFFile;
import com.luneruniverse.minecraft.hlmcl.PrimitiveType;

import net.querz.nbt.tag.Tag;

public abstract class ExprNode extends Node {
	
	public ExprNode(ParserRuleContext context) {
		super(context);
	}
	
	public abstract PrimitiveType getType();
	public abstract Optional<Tag<?>> preCompute();
	
	public abstract void compileTo(MCFFile file);
	
}
