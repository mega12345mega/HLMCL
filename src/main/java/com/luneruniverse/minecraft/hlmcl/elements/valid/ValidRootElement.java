package com.luneruniverse.minecraft.hlmcl.elements.valid;

import java.util.List;
import java.util.Random;

import com.luneruniverse.minecraft.hlmcl.elements.syntax.SyntaxRootElement;
import com.luneruniverse.minecraft.hlmcl.globals.GlobalList;
import com.luneruniverse.minecraft.hlmcl.globals.valid.ValidGlobal;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;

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
		int programId = new Random().nextInt();
		
		FunctionOutput init = datapack.getInitFunctionBundle().getEntry();
		init.println("execute unless data storage hlmcl:data globals run data modify storage hlmcl:data globals set value {}");
		init.println("execute unless data storage hlmcl:data globals.immortal run data modify storage hlmcl:data globals.immortal set value {}");
		init.println("execute unless predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"program_id\"},test:" + programId + "} run data modify storage hlmcl:data globals.program set value {}");
		init.println("data modify storage hlmcl:data program_id set value " + programId);
		init.println("data modify storage hlmcl:data globals.runtime set value {}");
		
		for (ValidGlobal<?> global : globals)
			global.compileTo(datapack);
	}
	
}
