package com.luneruniverse.minecraft.hlmcl.path;

public abstract class ListPathElement implements PathElement {
	
	@Override
	public boolean isForList() {
		return true;
	}
	
	@Override
	public boolean isForCompound() {
		return false;
	}
	
}
