package com.luneruniverse.minecraft.hlmcl.globals.valid;

import com.luneruniverse.minecraft.hlmcl.elements.valid.ValidElement;
import com.luneruniverse.minecraft.hlmcl.globals.syntax.SyntaxGlobal;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.state.DatapackState;

public abstract class ValidGlobal extends ValidElement<DatapackState, DatapackOutput> {
	
	public ValidGlobal(SyntaxGlobal<?> syntax, DatapackState state) {
		super(syntax, state);
	}
	
	@Override
	public SyntaxGlobal<?> getSyntax() {
		return (SyntaxGlobal<?>) super.getSyntax();
	}
	
	@Override
	public abstract ValidGlobal simplify();
	
	@Override
	public abstract void compileTo(DatapackOutput datapack);
	
}
