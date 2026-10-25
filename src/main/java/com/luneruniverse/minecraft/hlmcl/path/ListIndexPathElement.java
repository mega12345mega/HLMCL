package com.luneruniverse.minecraft.hlmcl.path;

import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.nbt.AbstractListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;

public class ListIndexPathElement implements PathElement {
	
	private final int index;
	
	public ListIndexPathElement(int index) {
		this.index = index;
	}
	
	public int getIndex() {
		return index;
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
		return true;
	}
	
	@Override
	public int set(Tag tag, Tag value) {
		if (tag instanceof AbstractListTag listTag) {
			int actualIndex = (index < 0 ? listTag.size() + index : index);
			if (0 <= actualIndex && actualIndex < listTag.size()) {
				if (!value.equals(listTag.get(actualIndex))) { // Minecraft quirk; should be castedValue.equals(...)
					Tag castedValue = PathElement.copyAndCast(listTag, value);
					if (castedValue != null) {
						listTag.set(actualIndex, castedValue);
						return 1;
					}
				}
			}
		}
		return 0;
	}
	
	@Override
	public Stream<Tag> getOrCreate(Tag tag, PathTarget child) {
		return get(tag);
	}
	
	@Override
	public Stream<Tag> get(Tag tag) {
		if (tag instanceof AbstractListTag listTag) {
			int actualIndex = (index < 0 ? listTag.size() + index : index);
			if (0 <= actualIndex && actualIndex < listTag.size())
				return Stream.of(listTag.get(actualIndex));
			return Stream.empty();
		}
		return Stream.empty();
	}
	
	@Override
	public boolean requiresDot() {
		return false;
	}
	
	@Override
	public String toString() {
		return "[" + index + "]";
	}
	
}
