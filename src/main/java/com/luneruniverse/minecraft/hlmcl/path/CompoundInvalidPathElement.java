package com.luneruniverse.minecraft.hlmcl.path;

import java.util.Optional;

import io.github.ensgijs.nbt.tag.Tag;

public class CompoundInvalidPathElement extends CompoundPathElement {
	
	@Override
	public boolean isLiteral() {
		return false;
	}
	
	@Override
	public Optional<Tag<?>> get(Tag<?> tag) {
		throw new UnsupportedOperationException();
	}
	
	@Override
	public void set(Tag<?> tag, Tag<?> value) {
		throw new UnsupportedOperationException();
	}
	
}
