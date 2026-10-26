package com.luneruniverse.minecraft.hlmcl.nbt;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class ByteArrayTag extends AbstractListTag {
	
	private final List<ByteTag> list;
	
	private ByteArrayTag(List<ByteTag> list) {
		this.list = list;
	}
	public ByteArrayTag() {
		this(new ArrayList<>());
	}
	
	@Override
	public void add(int index, Tag tag) {
		list.add(index, tag.asByteTag());
	}
	
	@Override
	public void set(int index, Tag tag) {
		list.set(index, tag.asByteTag());
	}
	
	@Override
	public void remove(int index) {
		list.remove(index);
	}
	
	@Override
	public ByteTag get(int index) {
		return list.get(index);
	}
	
	@Override
	public boolean isAllowed(Tag tag) {
		return tag instanceof ByteTag;
	}
	
	@Override
	public List<ByteTag> asList() {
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
	public ByteArrayTag copy() {
		List<ByteTag> list = new ArrayList<>();
		this.list.forEach(tag -> list.add(tag.copy()));
		return new ByteArrayTag(list);
	}
	
	@Override
	public int hashCode() {
		return list.hashCode();
	}
	
	@Override
	public boolean equals(Object obj) {
		return obj instanceof ByteArrayTag byteArrayTag && list.equals(byteArrayTag.list);
	}
	
	@Override
	public String toString(SNBTForm form) {
		StringBuilder output = new StringBuilder("[B;");
		for (ByteTag tag : list) {
			if (output.length() > 3)
				output.append(',');
			output.append(form.getSpace());
			output.append(tag.toString(form));
		}
		output.append("]");
		return output.toString();
	}
	
}
