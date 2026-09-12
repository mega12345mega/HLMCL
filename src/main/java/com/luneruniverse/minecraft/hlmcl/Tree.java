package com.luneruniverse.minecraft.hlmcl;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public class Tree<T> {
	
	private final T value;
	private final List<Tree<T>> children;
	
	public Tree(T value, List<Tree<T>> children) {
		this.value = value;
		this.children = children;
	}
	@SafeVarargs
	public Tree(T value, Tree<T>... children) {
		this(value, Arrays.asList(children));
	}
	public Tree(T value) {
		this(value, Collections.emptyList());
	}
	
	public T getValue() {
		return value;
	}
	
	public List<Tree<T>> getChildren() {
		return children;
	}
	
	public <U> Tree<U> map(Function<T, U> mapper) {
		return new Tree<>(mapper.apply(value), children.stream().map(child -> child.map(mapper)).toList());
	}
	
	public void appendTo(StringBuilder builder) {
		if (children.isEmpty()) {
			builder.append(value);
			return;
		}
		
		builder.append('(');
		builder.append(value);
		for (Tree<T> child : children) {
			builder.append(' ');
			child.appendTo(builder);
		}
		builder.append(')');
	}
	
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		appendTo(builder);
		return builder.toString();
	}
	
}
