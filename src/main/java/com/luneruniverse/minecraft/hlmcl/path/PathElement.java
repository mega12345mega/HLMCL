package com.luneruniverse.minecraft.hlmcl.path;

import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.nbt.AbstractListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ByteArrayTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ByteTag;
import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.IntArrayTag;
import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.LongArrayTag;
import com.luneruniverse.minecraft.hlmcl.nbt.LongTag;
import com.luneruniverse.minecraft.hlmcl.nbt.NumberTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;

public interface PathElement {
	public static boolean matches(CompoundTag filter, CompoundTag tag) {
		return filter.asStream().allMatch(entry -> entry.getValue().equals(tag.get(entry.getKey())));
	}
	public static Tag copyAndCast(AbstractListTag target, Tag value) {
		return switch (target) {
			case ListTag _ -> value.copy();
			case ByteArrayTag _ -> {
				if (value instanceof NumberTag numberTag)
					yield new ByteTag(numberTag.asByte());
				yield null;
			}
			case IntArrayTag _ -> {
				if (value instanceof NumberTag numberTag)
					yield new IntTag(numberTag.asInt());
				yield null;
			}
			case LongArrayTag _ -> {
				if (value instanceof NumberTag numberTag)
					yield new LongTag(numberTag.asLong());
				yield null;
			}
		};
	}
	
	public PathTarget getTarget();
	public boolean isRootFilter();
	public boolean isValidArrayPath();
	/// Returns:
	/// * The number of changes made
	/// * Excluding auto-generated parents
	/// * Including when `[]` or `[<index>]` sets a value that gets casted back to the original
	/// * Including when `[]` fails to auto-generate a list entry due to incoming type
	/// * Excluding when `[]` removes list entries to due to incoming type
	/// 
	/// Note that, even if this returns 0, the tag may have been changed,
	/// and likewise, if this doesn't return 0, the tag may still be the same
	/// 
	/// @param tag
	/// @param value
	/// @return The number of changes made
	public int set(Tag tag, Tag value);
	public Stream<Tag> getOrCreate(Tag tag, PathTarget child);
	public Stream<Tag> get(Tag tag);
	public boolean requiresDot();
	@Override
	public String toString();
}
