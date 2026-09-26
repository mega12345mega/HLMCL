package com.luneruniverse.minecraft.hlmcl.globals.valid;

import com.luneruniverse.minecraft.hlmcl.globals.GlobalList;
import com.luneruniverse.minecraft.hlmcl.globals.VariableGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.VariablePersistence;
import com.luneruniverse.minecraft.hlmcl.globals.syntax.SyntaxGlobal;
import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;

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
		String path = getGlobal().getPersistence() + "." + getGlobal().getName();
		String set = "data modify storage hlmcl:data globals." + path + " set value "
				+ (getGlobal().getType().isAny() ? new IntTag() : getGlobal().getType().asPrimitive().newDefaultTag());
		datapack.getFunctionBundle("-init").getEntry().println(getGlobal().getPersistence() == VariablePersistence.RUNTIME
				? set : "execute unless data storage hlmcl:data globals." + path + " run " + set);
	}
	
}
