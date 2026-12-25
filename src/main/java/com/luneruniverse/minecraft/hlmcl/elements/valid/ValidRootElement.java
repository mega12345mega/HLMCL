package com.luneruniverse.minecraft.hlmcl.elements.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.elements.syntax.SyntaxRootElement;
import com.luneruniverse.minecraft.hlmcl.globals.GlobalList;
import com.luneruniverse.minecraft.hlmcl.globals.valid.ValidGlobal;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;

public class ValidRootElement extends ValidElement<DatapackOutput> {
	
	private final List<ValidGlobal<?>> globals;
	
	public ValidRootElement(SyntaxRootElement syntax, GlobalList state, List<ValidGlobal<?>> globals) {
		super(syntax, state);
		this.globals = globals;
	}
	
	@Override
	public SyntaxRootElement getSyntax() {
		return (SyntaxRootElement) super.getSyntax();
	}
	
	@Override
	public GlobalList getState() {
		return (GlobalList) super.getState();
	}
	
	@Override
	public String toString() {
		return globals.stream().map(ValidGlobal::toString).reduce((a, b) -> a + "\n\n" + b).orElse("<empty root>");
	}
	
	@Override
	public ValidRootElement simplify() {
		return new ValidRootElement(getSyntax(), getState(), globals.stream().<ValidGlobal<?>>map(ValidGlobal::simplify).toList());
	}
	
	@Override
	public void compileTo(DatapackOutput datapack) {
		datapack.getInitFunctionBundle().getEntry().printInternalFunction(".init_setup", Integer.toString(datapack.getProgramId()));
		
		for (ValidGlobal<?> global : globals)
			global.compileTo(datapack);
	}
	
}
