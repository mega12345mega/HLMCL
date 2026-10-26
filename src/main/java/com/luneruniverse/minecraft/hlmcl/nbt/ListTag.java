package com.luneruniverse.minecraft.hlmcl.nbt;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class ListTag extends AbstractListTag {
	
	private final List<Tag> list;
	
	private ListTag(List<Tag> list) {
		this.list = list;
	}
	public ListTag() {
		this(new ArrayList<>());
	}
	
	@Override
	public void add(int index, Tag tag) {
		list.add(index, tag);
	}
	
	@Override
	public void set(int index, Tag tag) {
		list.set(index, tag);
	}
	
	@Override
	public void remove(int index) {
		list.remove(index);
	}
	
	@Override
	public Tag get(int index) {
		return list.get(index);
	}
	
	@Override
	public boolean isAllowed(Tag tag) {
		return true;
	}
	
	@Override
	public List<Tag> asList() {
		return list;
	}
	
	@Override
	public Stream<Tag> asStream() {
		return list.stream();
	}
	
	@Override
	public void clear() {
		list.clear();
	}
	
	@Override
	public int size() {
		return list.size();
	}
	
	@Override
	public ListTag copy() {
		List<Tag> list = new ArrayList<>();
		this.list.forEach(tag -> list.add(tag.copy()));
		return new ListTag(list);
	}
	
	@Override
	public int hashCode() {
		return list.hashCode();
	}
	
	@Override
	public boolean equals(Object obj) {
		return obj instanceof ListTag listTag && list.equals(listTag.list);
	}
	
	@Override
	public String toString(SNBTForm form) {
		return "[" + asStream().map(tag -> tag.toString(form)).reduce((a, b) -> a + "," + form.getSpace() + b).orElse("") + "]";
	}
	
}
