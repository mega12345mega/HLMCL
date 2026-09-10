package com.luneruniverse.minecraft.hlmcl.path;

import java.util.Optional;

import io.github.ensgijs.nbt.tag.Tag;

public interface PathElement {
	public boolean isForList();
	public boolean isForCompound();
	public boolean isLiteral();
	public Optional<Tag<?>> get(Tag<?> tag);
	public void set(Tag<?> tag, Tag<?> value);
}
