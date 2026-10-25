package com.luneruniverse.minecraft.hlmcl.path;

import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.nbt.AbstractListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;

public class ListEntriesPathElement implements PathElement {
	
	public ListEntriesPathElement() {}
	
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
			Tag castedValue = PathElement.copyAndCast(listTag, value);
			
			if (listTag.isEmpty()) {
				if (castedValue != null)
					listTag.add(castedValue);
				return 1; // Minecraft quirk; should be 0 when castedValue == null
			}
			
			if (castedValue == null) {
				listTag.clear();
				return 0; // Minecraft quirk; should be listTag.size()
			}
			
			int numSet = 0;
			for (int i = 0; i < listTag.size(); i++) {
				if (value.equals(listTag.get(i))) // Minecraft quirk; should be castedValue.equals(...)
					continue;
				listTag.set(i, castedValue.copy());
				numSet++;
			}
			return numSet;
		}
		return 0;
	}
	
	@Override
	public Stream<Tag> getOrCreate(Tag tag, PathTarget child) {
		if (tag instanceof AbstractListTag listTag) {
			if (listTag.isEmpty()) {
				Tag value = child.newDefaultTag();
				if (listTag.isAllowed(value))
					listTag.add(value);
			}
			return listTag.asStream();
		}
		return Stream.empty();
	}
	
	@Override
	public Stream<Tag> get(Tag tag) {
		if (tag instanceof AbstractListTag listTag)
			return listTag.asStream();
		return Stream.empty();
	}
	
	@Override
	public boolean requiresDot() {
		return false;
	}
	
	@Override
	public String toString() {
		return "[]";
	}
	
}
