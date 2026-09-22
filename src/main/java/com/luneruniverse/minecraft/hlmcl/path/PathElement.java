package com.luneruniverse.minecraft.hlmcl.path;

import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.nbt.Tag;

public interface PathElement {
	public boolean isForList();
	public boolean isForCompound();
	public boolean isLiteral();
	public Optional<Tag> get(Tag tag);
	public void set(Tag tag, Tag value);
}
