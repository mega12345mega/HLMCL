package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

public class RootNode extends Node {
	
	private final CodeNode code;
	
	public RootNode(ParserRuleContext context, CodeNode code) {
		super(context);
		this.code = code;
	}
	
	public CodeNode getCode() {
		return code;
	}
	
	@Override
	public String toString() {
		return "(root " + code + ")";
	}
	
}
