package com.luneruniverse.minecraft.hlmcl.path;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import io.github.ensgijs.nbt.tag.Tag;

public class Path {
	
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
	
	/**
	 * Only validates and parses the path up until the first non-literal element
	 */
	public static Optional<Path> parse(String path) {
		StringReader reader = new StringReader(path);
		boolean compoundFilterAllowed = true;
		List<PathElement> elements = new ArrayList<>();
		
		try {
			loop: while (reader.canRead()) {
				switch (reader.peek()) {
					case '"', '\'' -> {
						elements.add(new CompoundKeyPathElement(reader.readString()));
						compoundFilterAllowed = true;
					}
					case '[' -> {
						reader.skip();
						
						if (!reader.canRead())
							return Optional.empty();
						
						switch (reader.peek()) {
							case '{', ']' -> {
								elements.add(new ListFilterPathElement());
								break loop;
							}
							default -> {
								elements.add(new ListIndexPathElement(reader.readInt()));
								if (!(reader.canRead() && reader.read() == ']'))
									return Optional.empty();
							}
						}
						
						compoundFilterAllowed = false;
					}
					case '{' -> {
						if (!compoundFilterAllowed)
							return Optional.empty();
						
						elements.add(new CompoundFilterPathElement());
						break loop;
					}
					default -> {
						int start = reader.getCursor();
						
						while (reader.canRead() && !requiresQuotesForName(reader.peek()))
							reader.skip();
						
						if (start == reader.getCursor())
							return Optional.empty();
						
						elements.add(new CompoundKeyPathElement(reader.getString().substring(start, reader.getCursor())));
						compoundFilterAllowed = true;
					}
				}
				
				if (reader.canRead()) {
					switch (reader.peek()) {
						case '.' -> {
							compoundFilterAllowed = false;
							reader.skip();
						}
						case '[', '{' -> {}
						default -> { return Optional.empty(); }
					}
				}
			}
		} catch (CommandSyntaxException e) {
			return Optional.empty();
		}
		
		if (elements.isEmpty())
			return Optional.empty();
		return Optional.of(new Path(elements));
	}
	
	private final List<PathElement> elements;
	private final PathElement firstElement;
	private final PathElement endElement;
	
	public Path(List<PathElement> elements) {
		if (elements.isEmpty())
			throw new IllegalArgumentException("elements cannot be empty");
		
		this.elements = elements;
		this.firstElement = elements.get(0);
		this.endElement = elements.get(elements.size() - 1);
	}
	
	public List<PathElement> getElements() {
		return elements;
	}
	
	public PathElement getFirstElement() {
		return firstElement;
	}
	
	public PathElement getEndElement() {
		return endElement;
	}
	
	public boolean isOneElement() {
		return elements.size() == 1;
	}
	
	public Path next() {
		if (isOneElement())
			throw new IllegalStateException("There is nothing after this");
		
		return new Path(elements.subList(1, elements.size()));
	}
	
	public boolean isForList() {
		return firstElement.isForList();
	}
	
	public boolean isForCompound() {
		return firstElement.isForCompound();
	}
	
	public boolean isLiteral() {
		return endElement.isLiteral();
	}
	
	public Optional<Tag<?>> get(Tag<?> tag) {
		Optional<Tag<?>> output = Optional.of(tag);
		for (PathElement element : elements)
			output = output.flatMap(element::get);
		return output;
	}
	
	public Tag<?> set(Tag<?> tag, Tag<?> value) {
		tag = tag.clone();
		Tag<?> output = tag;
		
		for (int i = 0; i < elements.size() - 1; i++) {
			Optional<Tag<?>> optionalTag = elements.get(i).get(tag);
			if (optionalTag.isEmpty())
				return output;
			tag = optionalTag.get();
		}
		
		elements.get(elements.size() - 1).set(tag, value);
		
		return output;
	}
	
}
