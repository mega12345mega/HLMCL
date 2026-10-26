package com.luneruniverse.minecraft.hlmcl.path;

import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.nbt.AbstractListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.SNBTForm;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;

public class ListFilterPathElement implements PathElement {
	
	private final CompoundTag filter;
	
	public ListFilterPathElement(CompoundTag filter) {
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
		return PathTarget.LIST;
	}
	
	@Override
	public boolean isRootFilter() {
		return false;
	}
	
	@Override
	public boolean isValidArrayPath() {
		return false;
	}
	
	@Override
	public int set(Tag tag, Tag value) {
		if (tag instanceof ListTag listTag) { // Minecraft quirk; should be instanceof AbstractListTag
			if (listTag.isEmpty()) { // Minecraft quirk; makes no sense
				listTag.add(value);
				return 1;
			}
			
			int numSet = 0;
			for (int i = 0; i < listTag.size(); i++) {
				if (listTag.get(i) instanceof CompoundTag compoundTag && matches(compoundTag)) {
					if (value.equals(listTag.get(i)))
						continue;
					listTag.set(i, value.copy());
					numSet++;
				}
			}
			return numSet;
		}
		return 0;
	}
	
	@Override
	public Stream<Tag> getOrCreate(Tag tag, PathTarget child) {
		if (tag instanceof AbstractListTag listTag) {
			Tag[] output = listTag.asStream().filter(
					entry -> entry instanceof CompoundTag compoundTag && matches(compoundTag)).toArray(Tag[]::new);
			if (output.length == 0) {
				if (listTag.isAllowed(filter)) {
					Tag value = filter.copy();
					listTag.add(value);
					return Stream.of(value);
				}
			}
			return Stream.of(output);
		}
		return Stream.empty();
	}
	
	@Override
	public Stream<Tag> get(Tag tag) {
		if (tag instanceof AbstractListTag listTag)
			return listTag.asStream().filter(entry -> entry instanceof CompoundTag compoundTag && matches(compoundTag));
		return Stream.empty();
	}
	
	@Override
	public boolean requiresDot() {
		return false;
	}
	
	@Override
	public String toString() {
		return "[" + filter.toString(SNBTForm.MINIMIZED) + "]";
	}
	
}
