package com.luneruniverse.minecraft.hlmcl.elements.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.elements.syntax.SyntaxRootElement;
import com.luneruniverse.minecraft.hlmcl.globals.valid.ValidGlobal;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.state.DatapackState;

public class ValidRootElement extends ValidElement<DatapackState, DatapackOutput> {
	
	private final List<ValidGlobal> globals;
	
	public ValidRootElement(SyntaxRootElement syntax, DatapackState state, List<ValidGlobal> globals) {
		super(syntax, state);
		this.globals = globals;
	}
	
	@Override
	public SyntaxRootElement getSyntax() {
		return (SyntaxRootElement) super.getSyntax();
	}
	
	@Override
	public String toString() {
		return globals.stream().map(ValidGlobal::toString).reduce((a, b) -> a + "\n" + b).orElse("<empty root>");
	}
	
	@Override
	public ValidRootElement simplify() {
		return new ValidRootElement(getSyntax(), getState(), globals.stream().map(ValidGlobal::simplify).toList());
	}
	
	@Override
	public void compileTo(DatapackOutput datapack) {
		for (ValidGlobal global : globals)
			global.compileTo(datapack);
	}
	
}
