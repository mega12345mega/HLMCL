package com.luneruniverse.minecraft.hlmcl.globals;

import com.luneruniverse.minecraft.hlmcl.types.Type;

public class VariableGlobal extends Global {
	
	private final String name;
	private final VariablePersistence persistence;
	private final Type type;
	
	public VariableGlobal(String name, VariablePersistence persistence, Type type) {
		this.name = name;
		this.persistence = persistence;
		this.type = type;
	}
	
	@Override
	public String getName() {
		return name;
	}
	
	@Override
	public String toString() {
		return persistence + " " + type.getTypeString() + " " + name;
	}
	
	@Override
	public boolean addToList(GlobalList list) {
		if (list.hasVariable(name))
			return false;
		list.addVariable(this);
		return true;
	}
	
	public VariablePersistence getPersistence() {
		return persistence;
	}
	
	public Type getType() {
		return type;
	}
	
}
