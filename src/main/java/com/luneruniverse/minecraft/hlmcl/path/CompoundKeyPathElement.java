package com.luneruniverse.minecraft.hlmcl.path;

import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.SNBTForm;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;

public class CompoundKeyPathElement implements PathElement {
	
	public static boolean requiresQuotesForName(char c) {
		return c == ' ' || c == '"' || c == '\'' || c == '[' || c == ']' || c == '.' || c == '{' || c == '}';
	}
	
	public static boolean requiresQuotesForName(String str) {
		for (char c : str.toCharArray()) {
			if (requiresQuotesForName(c))
				return true;
		}
		return false;
	}
	
	private final String key;
	private final CompoundTag filter;
	
	public CompoundKeyPathElement(String key, CompoundTag filter) {
		this.key = key;
		this.filter = filter;
	}
	public CompoundKeyPathElement(String key) {
		this(key, null);
	}
	
	public String getKey() {
		return key;
	}
	
	public CompoundTag getFilter() {
		return filter;
	}
	
	public boolean matches(Tag tag) {
		return filter == null || tag instanceof CompoundTag compoundTag && PathElement.matches(filter, compoundTag);
	}
	
	@Override
	public PathTarget getTarget() {
		return PathTarget.COMPOUND;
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
		if (tag instanceof CompoundTag compoundTag) {
			Tag oldValue = compoundTag.get(key);
			if (matches(oldValue) && !value.equals(oldValue)) {
				compoundTag.set(key, value.copy());
				return 1;
			}
		}
		return 0;
	}
	
	@Override
	public Stream<Tag> getOrCreate(Tag tag, PathTarget child) {
		if (tag instanceof CompoundTag compoundTag) {
			Tag value = compoundTag.get(key);
			if (value == null) {
				value = (filter == null ? child.newDefaultTag() : filter.copy());
				compoundTag.set(key, value);
				return Stream.of(value);
			}
			if (matches(value))
				return Stream.of(value);
		}
		return Stream.empty();
	}
	
	@Override
	public Stream<Tag> get(Tag tag) {
		if (tag instanceof CompoundTag compoundTag) {
			Tag value = compoundTag.get(key);
			if (value != null && matches(value))
				return Stream.of(value);
		}
		return Stream.empty();
	}
	
	@Override
	public boolean requiresDot() {
		return true;
	}
	
	@Override
	public String toString() {
		return (requiresQuotesForName(key) ? StringTag.quote(key) : key) + (filter == null ? "" : filter.toString(SNBTForm.MINIMIZED));
	}
	
}
