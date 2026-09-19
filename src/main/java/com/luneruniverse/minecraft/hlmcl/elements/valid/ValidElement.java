package com.luneruniverse.minecraft.hlmcl.elements.valid;

import com.luneruniverse.minecraft.hlmcl.elements.syntax.SyntaxElement;

public abstract class ValidElement<S, O> {
	
	private final SyntaxElement<?, S> syntax;
	private final S state;
	
	public ValidElement(SyntaxElement<?, S> syntax, S state) {
		this.syntax = syntax;
		this.state = state;
	}
	
	public SyntaxElement<?, S> getSyntax() {
		return syntax;
	}
	
	public S getState() {
		return state;
	}
	
	@Override
	public abstract String toString();
	
	public abstract ValidElement<S, O> simplify();
	public abstract void compileTo(O output);
	
}
