package com.luneruniverse.minecraft.hlmcl.nbt;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class LongArrayTag extends AbstractListTag {
	
	private final List<LongTag> list;
	
	private LongArrayTag(List<LongTag> list) {
		this.list = list;
	}
	public LongArrayTag() {
		this(new ArrayList<>());
	}
	
	@Override
	public void add(int index, Tag tag) {
		list.add(index, tag.asLongTag());
	}
	
	@Override
	public void set(int index, Tag tag) {
		list.set(index, tag.asLongTag());
	}
	
	@Override
	public void remove(int index) {
		list.remove(index);
	}
	
	@Override
	public LongTag get(int index) {
		return list.get(index);
	}
	
	@Override
	public boolean isAllowed(Tag tag) {
		return tag instanceof LongTag;
	}
	
	@Override
	public List<LongTag> asList() {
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
	public LongArrayTag copy() {
		List<LongTag> list = new ArrayList<>();
		this.list.forEach(tag -> list.add(tag.copy()));
		return new LongArrayTag(list);
	}
	
	@Override
	public int hashCode() {
		return list.hashCode();
	}
	
	@Override
	public boolean equals(Object obj) {
		return obj instanceof LongArrayTag longArrayTag && list.equals(longArrayTag.list);
	}
	
	@Override
	public String toString(SNBTForm form) {
		StringBuilder output = new StringBuilder("[L;");
		for (LongTag tag : list) {
			if (output.length() > 3)
				output.append(',');
			output.append(form.getSpace());
			output.append(tag.toString(form));
		}
		output.append("]");
		return output.toString();
	}
	
}
