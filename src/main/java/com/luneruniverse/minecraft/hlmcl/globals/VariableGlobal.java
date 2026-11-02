package com.luneruniverse.minecraft.hlmcl.globals;

import com.luneruniverse.minecraft.hlmcl.state.Variable;

public class VariableGlobal extends Global {
	
	private final Variable variable;
	
	public VariableGlobal(Variable variable) {
		if (!variable.isGlobal())
			throw new IllegalArgumentException("variable must be global");
		
		this.variable = variable;
	}
	
	@Override
	public String getName() {
		return variable.getName();
	}
	
	@Override
	public String toString() {
		return variable.getGlobalPersistence() + " " + variable.getType().getTypeString() + " " + variable.getName();
	}
	
	@Override
	public boolean addToList(GlobalList list) {
		if (list.hasVariable(variable.getName()))
			return false;
		list.addVariable(this);
		return true;
	}
	
	public Variable getVariable() {
		return variable;
	}
	
}
