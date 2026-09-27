package com.luneruniverse.minecraft.hlmcl.globals.valid;

import com.luneruniverse.minecraft.hlmcl.elements.valid.ValidElement;
import com.luneruniverse.minecraft.hlmcl.globals.Global;
import com.luneruniverse.minecraft.hlmcl.globals.GlobalList;
import com.luneruniverse.minecraft.hlmcl.globals.syntax.SyntaxGlobal;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;

public abstract class ValidGlobal<G extends Global> extends ValidElement<DatapackOutput> {
	
	private final G global;
	
	public ValidGlobal(SyntaxGlobal<?, G> syntax, GlobalList state, G global) {
		super(syntax, state);
		this.global = global;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public SyntaxGlobal<?, G> getSyntax() {
		return (SyntaxGlobal<?, G>) super.getSyntax();
	}
	
	@Override
	public GlobalList getState() {
		return (GlobalList) super.getState();
	}
	
	public G getGlobal() {
		return global;
	}
	
	@Override
	public abstract ValidGlobal<G> simplify();
	
	@Override
	public abstract void compileTo(DatapackOutput datapack);
	
}
