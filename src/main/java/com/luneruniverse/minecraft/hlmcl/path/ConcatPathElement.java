package com.luneruniverse.minecraft.hlmcl.path;

import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.nbt.Tag;

public class ConcatPathElement implements PathElement {
	
	private final PathElement[] elements;
	
	public ConcatPathElement(PathElement... elements) {
		if (elements.length == 0)
			throw new IllegalArgumentException("elements cannot be empty");
		
		this.elements = elements;
	}
	
	public PathElement[] getElements() {
		return elements;
	}
	
	@Override
	public PathTarget getTarget() {
		return elements[0].getTarget();
	}
	
	@Override
	public boolean isRootFilter() {
		return elements.length == 1 && elements[0].isRootFilter();
	}
	
	@Override
	public boolean isValidArrayPath() {
		return elements.length == 1 && elements[0].isValidArrayPath();
	}
	
	@Override
	public int set(Tag tag, Tag value) {
		Stream<Tag> stream = getOrCreateParents(tag);
		return stream.map(target -> elements[elements.length - 1].set(target, value)).reduce(0, (a, b) -> a + b);
	}
	
	@Override
	public Stream<Tag> getOrCreate(Tag tag, PathTarget child) {
		Stream<Tag> stream = getOrCreateParents(tag);
		stream = stream.flatMap(value -> elements[elements.length - 1].getOrCreate(value, child));
		return stream;
	}
	
	private Stream<Tag> getOrCreateParents(Tag tag) {
		Stream<Tag> stream = Stream.of(tag);
		for (int i = 0; i < elements.length - 1; i++) {
			PathElement element = elements[i];
			PathTarget nextTarget = elements[i + 1].getTarget();
			stream = stream.flatMap(value -> element.getOrCreate(value, nextTarget));
		}
		return stream;
	}
	
	@Override
	public Stream<Tag> get(Tag tag) {
		Stream<Tag> stream = Stream.of(tag);
		for (PathElement element : elements)
			stream = stream.flatMap(element::get);
		return stream;
	}
	
	@Override
	public boolean requiresDot() {
		return elements[0].requiresDot();
	}
	
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		for (PathElement element : elements) {
			if (!builder.isEmpty() && element.requiresDot())
				builder.append('.');
			builder.append(element);
		}
		return builder.toString();
	}
	
}
