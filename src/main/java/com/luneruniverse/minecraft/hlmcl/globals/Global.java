package com.luneruniverse.minecraft.hlmcl.globals;

public abstract class Global {
	
	public abstract String getName();
	
	@Override
	public abstract String toString();
	
	public abstract boolean addToList(GlobalList list);
	
}
