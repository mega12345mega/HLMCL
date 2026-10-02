package com.luneruniverse.minecraft.hlmcl.nbt;

public abstract sealed class CollectionTag extends Tag permits AbstractListTag, CompoundTag {
	public abstract void clear();
	public abstract int size();
	
	public boolean isEmpty() {
		return size() == 0;
	}
}
