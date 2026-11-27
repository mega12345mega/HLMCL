package com.luneruniverse.minecraft.hlmcl.output;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Supplier;

public class StringOutput {
	
	private final StringBuilder builder;
	private final StringBuilder suffix;
	private final SortedMap<Integer, List<Supplier<String>>> insertions;
	
	public StringOutput(String prefix, String suffix) {
		this.builder = new StringBuilder(prefix);
		this.suffix = new StringBuilder(suffix);
		this.insertions = new TreeMap<>();
	}
	public StringOutput(String prefix) {
		this(prefix, "");
	}
	public StringOutput() {
		this("");
	}
	
	public StringBuilder getBuilder() {
		return builder;
	}
	
	public StringBuilder getSuffix() {
		return suffix;
	}
	
	public StringOutput append(String str) {
		builder.append(str);
		return this;
	}
	
	public StringOutput append(char c) {
		builder.append(c);
		return this;
	}
	
	public StringOutput append(int i) {
		builder.append(i);
		return this;
	}
	
	public StringOutput append(Supplier<String> insertion) {
		insertions.computeIfAbsent(builder.length(), index -> new ArrayList<>(1)).add(insertion);
		return this;
	}
	
	public StringOutput appendSuffix(String str) {
		suffix.append(str);
		return this;
	}
	
	public StringOutput appendSuffix(char c) {
		suffix.append(c);
		return this;
	}
	
	public StringOutput appendSuffix(int i) {
		suffix.append(i);
		return this;
	}
	
	@Override
	public String toString() {
		StringBuilder output = new StringBuilder();
		
		int prevIndex = 0;
		for (Map.Entry<Integer, List<Supplier<String>>> insertions : this.insertions.entrySet()) {
			output.append(builder, prevIndex, insertions.getKey());
			for (Supplier<String> insertion : insertions.getValue())
				output.append(insertion.get());
			prevIndex = insertions.getKey();
		}
		output.append(builder, prevIndex, builder.length());
		
		output.append(suffix);
		
		return output.toString();
	}
	
}
