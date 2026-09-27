package com.luneruniverse.minecraft.hlmcl.elements.valid;

import com.luneruniverse.minecraft.hlmcl.elements.syntax.SyntaxElement;

public abstract class ValidElement<O> {
	
	private final SyntaxElement<?, ?> syntax;
	private final Object state;
	
	public ValidElement(SyntaxElement<?, ?> syntax, Object state) {
		this.syntax = syntax;
		this.state = state;
	}
	
	public SyntaxElement<?, ?> getSyntax() {
		return syntax;
	}
	
	public Object getState() {
		return state;
	}
	
	@Override
	public abstract String toString();
	
	public abstract ValidElement<O> simplify();
	public abstract void compileTo(O output);
	
}
