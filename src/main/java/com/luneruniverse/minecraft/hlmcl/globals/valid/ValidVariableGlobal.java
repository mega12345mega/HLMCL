package com.luneruniverse.minecraft.hlmcl.globals.valid;

import com.luneruniverse.minecraft.hlmcl.globals.GlobalList;
import com.luneruniverse.minecraft.hlmcl.globals.VariableGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.VariablePersistence;
import com.luneruniverse.minecraft.hlmcl.globals.syntax.SyntaxGlobal;
import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.state.Variable;

public class ValidVariableGlobal extends ValidGlobal<VariableGlobal> {
	
	public ValidVariableGlobal(SyntaxGlobal<?, VariableGlobal> syntax, GlobalList state, VariableGlobal global) {
		super(syntax, state, global);
	}
	
	@Override
	public String toString() {
		return getGlobal().toString();
	}
	
	@Override
	public ValidVariableGlobal simplify() {
		return this;
	}
	
	@Override
	public void compileTo(DatapackOutput datapack) {
		Variable variable = getGlobal().getVariable();
		
		String set = "data modify storage hlmcl:data " + variable.getPath() + " set value "
				+ (variable.getType().isAny() ? new IntTag() : variable.getType().asPrimitive().newDefaultTag());
		datapack.getFunctionBundle("-init").getEntry().println(variable.getGlobalPersistence() == VariablePersistence.RUNTIME
				? set : "execute unless data storage hlmcl:data " + variable.getPath() + " run " + set);
	}
	
}
