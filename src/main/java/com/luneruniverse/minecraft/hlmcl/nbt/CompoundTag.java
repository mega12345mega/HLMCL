package com.luneruniverse.minecraft.hlmcl.nbt;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

public final class CompoundTag extends CollectionTag {
	
	private final Map<String, Tag> map;
	
	private CompoundTag(Map<String, Tag> map) {
		this.map = map;
	}
	public CompoundTag() {
		this(new HashMap<>());
	}
	
	public void set(String key, Tag value) {
		Objects.requireNonNull(value, "value cannot be null");
		map.put(key, value);
	}
	
	public void merge(CompoundTag overlay) {
		for (Map.Entry<String, Tag> overlayEntry : overlay.map.entrySet()) {
			if (map.get(overlayEntry.getKey()) instanceof CompoundTag currentCompound
					&& overlayEntry.getValue() instanceof CompoundTag overlayCompound) {
				currentCompound.merge(overlayCompound);
			} else {
				map.put(overlayEntry.getKey(), overlayEntry.getValue());
			}
		}
	}
	
	public void remove(String key) {
		map.remove(key);
	}
	
	public Tag get(String key) {
		return map.get(key);
	}
	
	public Map<String, Tag> asMap() {
		return map;
	}
	
	public Stream<Map.Entry<String, Tag>> asStream() {
		return map.entrySet().stream();
	}
	
	@Override
	public void clear() {
		map.clear();
	}
	
	@Override
	public int size() {
		return map.size();
	}
	
	@Override
	public CompoundTag copy() {
		Map<String, Tag> map = new HashMap<>();
		this.map.forEach((key, value) -> map.put(key, value.copy()));
		return new CompoundTag(map);
	}
	
	@Override
	public int hashCode() {
		return map.hashCode();
	}
	
	@Override
	public boolean equals(Object obj) {
		return obj instanceof CompoundTag compoundTag && map.equals(compoundTag.map);
	}
	
	@Override
	public String toString(SNBTForm form) {
		return "{" + asStream()
				.sorted(Map.Entry.comparingByKey())
				.map(entry -> StringTag.quoteIfRequired(entry.getKey()) + ":" + form.getSpace() + entry.getValue().toString(form))
				.reduce((a, b) -> a + "," + form.getSpace() + b).orElse("") + "}";
	}
	
}
