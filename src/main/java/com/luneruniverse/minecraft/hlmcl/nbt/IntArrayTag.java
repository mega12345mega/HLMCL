package com.luneruniverse.minecraft.hlmcl.nbt;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class IntArrayTag extends AbstractListTag {
	
	private final List<IntTag> list;
	
	private IntArrayTag(List<IntTag> list) {
		this.list = list;
	}
	public IntArrayTag() {
		this(new ArrayList<>());
	}
	
	@Override
	public void add(int index, Tag tag) {
		list.add(index, tag.asIntTag());
	}
	
	@Override
	public void set(int index, Tag tag) {
		list.set(index, tag.asIntTag());
	}
	
	@Override
	public void remove(int index) {
		list.remove(index);
	}
	
	@Override
	public IntTag get(int index) {
		return list.get(index);
	}
	
	@Override
	public boolean isAllowed(Tag tag) {
		return tag instanceof IntTag;
	}
	
	@Override
	public List<IntTag> asList() {
		return list;
	}
	
	@Override
	public Stream<Tag> asStream() {
		return list.stream().map(tag -> tag);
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
	public IntArrayTag copy() {
		List<IntTag> list = new ArrayList<>();
		this.list.forEach(tag -> list.add(tag.copy()));
		return new IntArrayTag(list);
	}
	
	@Override
	public int hashCode() {
		return list.hashCode();
	}
	
	@Override
	public boolean equals(Object obj) {
		return obj instanceof IntArrayTag intArrayTag && list.equals(intArrayTag.list);
	}
	
	@Override
	public String toString(SNBTForm form) {
		StringBuilder output = new StringBuilder("[I;");
		for (IntTag tag : list) {
			if (output.length() > 3)
				output.append(',');
			output.append(form.getSpace());
			output.append(tag.toString(form));
		}
		output.append("]");
		return output.toString();
	}
	
}
