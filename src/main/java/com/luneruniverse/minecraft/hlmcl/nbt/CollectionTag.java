package com.luneruniverse.minecraft.hlmcl.nbt;

public abstract sealed class CollectionTag extends Tag permits AbstractListTag, CompoundTag {
	public abstract int size();
}
