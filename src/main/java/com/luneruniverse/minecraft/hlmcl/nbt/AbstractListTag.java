package com.luneruniverse.minecraft.hlmcl.nbt;

import java.util.List;
import java.util.stream.Stream;

public abstract sealed class AbstractListTag extends CollectionTag permits ListTag, ByteArrayTag, IntArrayTag, LongArrayTag {
	public abstract void add(int index, Tag tag);
	public abstract void set(int index, Tag tag);
	public abstract void remove(int index);
	public abstract Tag get(int index);
	public abstract boolean isAllowed(Tag tag);
	
	public void add(Tag tag) {
		add(size(), tag);
	}
	
	public abstract List<? extends Tag> asList();
	public abstract Stream<Tag> asStream();
}
