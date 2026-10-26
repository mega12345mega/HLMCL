package com.luneruniverse.minecraft.hlmcl.path;

import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.SNBTForm;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;

/**
 * Doesn't allow modifying; see MC-161555 and MC-268393
 */
public class RootFilterPathElement implements PathElement {
	
	private final CompoundTag filter;
	
	public RootFilterPathElement(CompoundTag filter) {
		this.filter = filter;
	}
	
	public CompoundTag getFilter() {
		return filter;
	}
	
	public boolean matches(CompoundTag tag) {
		return PathElement.matches(filter, tag);
	}
	
	@Override
	public PathTarget getTarget() {
		return PathTarget.COMPOUND;
	}
	
	@Override
	public boolean isRootFilter() {
		return true;
	}
	
	@Override
	public boolean isValidArrayPath() {
		return false;
	}
	
	@Override
	public int set(Tag tag, Tag value) {
		return 0;
	}
	
	@Override
	public Stream<Tag> getOrCreate(Tag tag, PathTarget child) {
		return get(tag);
	}
	
	@Override
	public Stream<Tag> get(Tag tag) {
		return tag instanceof CompoundTag compoundTag && matches(compoundTag) ? Stream.of(tag) : Stream.empty();
	}
	
	@Override
	public boolean requiresDot() {
		return false;
	}
	
	@Override
	public String toString() {
		return filter.toString(SNBTForm.MINIMIZED);
	}
	
}
