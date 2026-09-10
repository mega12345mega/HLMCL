package com.luneruniverse.minecraft.hlmcl.path;

public abstract class CompoundPathElement implements PathElement {
	
	@Override
	public boolean isForList() {
		return false;
	}
	
	@Override
	public boolean isForCompound() {
		return true;
	}
	
}
