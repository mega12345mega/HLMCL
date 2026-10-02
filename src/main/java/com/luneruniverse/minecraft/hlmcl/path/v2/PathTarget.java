package com.luneruniverse.minecraft.hlmcl.path.v2;

import java.util.function.Supplier;

import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;

public enum PathTarget {
	LIST(ListTag::new),
	COMPOUND(CompoundTag::new);
	
	private final Supplier<Tag> defaultTag;
	
	private PathTarget(Supplier<Tag> defaultTag) {
		this.defaultTag = defaultTag;
	}
	
	public Tag newDefaultTag() {
		return defaultTag.get();
	}
}
