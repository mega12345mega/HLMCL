package com.luneruniverse.minecraft.hlmcl.path;

import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.nbt.AbstractListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ByteArrayTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ByteTag;
import com.luneruniverse.minecraft.hlmcl.nbt.IntArrayTag;
import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.LongArrayTag;
import com.luneruniverse.minecraft.hlmcl.nbt.LongTag;
import com.luneruniverse.minecraft.hlmcl.nbt.NumberTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;

public class ListIndexPathElement extends ListPathElement {
	
	private final int index;
	
	public ListIndexPathElement(int index) {
		this.index = index;
	}
	
	public int getIndex() {
		return index;
	}
	
	@Override
	public boolean isLiteral() {
		return true;
	}
	
	@Override
	public Optional<Tag> get(Tag tag) {
		if (tag instanceof AbstractListTag listTag) {
			int actualIndex = (index < 0 ? listTag.size() + index : index);
			if (0 <= actualIndex && actualIndex < listTag.size())
				return Optional.of(listTag.get(actualIndex));
			return Optional.empty();
		}
		return Optional.empty();
	}
	
	@Override
	public void set(Tag tag, Tag value) {
		if (tag instanceof AbstractListTag abstractListTag) {
			int actualIndex = (index < 0 ? abstractListTag.size() + index : index);
			if (0 <= actualIndex && actualIndex < abstractListTag.size()) {
				switch (abstractListTag) {
					case ListTag listTag -> listTag.set(actualIndex, value);
					case ByteArrayTag byteArrayTag -> {
						if (value instanceof NumberTag number)
							byteArrayTag.set(actualIndex, new ByteTag(number.asByte()));
					}
					case IntArrayTag intArrayTag -> {
						if (value instanceof NumberTag number)
							intArrayTag.set(actualIndex, new IntTag(number.asInt()));
					}
					case LongArrayTag longArrayTag -> {
						if (value instanceof NumberTag number)
							longArrayTag.set(actualIndex, new LongTag(number.asLong()));
					}
				}
			}
		}
	}
	
}
