package com.luneruniverse.minecraft.hlmcl.path;

import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;

public class CompoundKeyPathElement extends CompoundPathElement {
	
	private final String key;
	
	public CompoundKeyPathElement(String key) {
		this.key = key;
	}
	
	public String getKey() {
		return key;
	}
	
	@Override
	public boolean isLiteral() {
		return true;
	}
	
	@Override
	public Optional<Tag> get(Tag tag) {
		if (tag instanceof CompoundTag compoundTag)
			return Optional.ofNullable(compoundTag.get(key));
		return Optional.empty();
	}
	
	@Override
	public void set(Tag tag, Tag value) {
		if (tag instanceof CompoundTag compoundTag)
			compoundTag.set(key, value);
	}
	
}
