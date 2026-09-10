package com.luneruniverse.minecraft.hlmcl.path;

import java.util.Optional;

import io.github.ensgijs.nbt.tag.ArrayTag;
import io.github.ensgijs.nbt.tag.ByteArrayTag;
import io.github.ensgijs.nbt.tag.ByteTag;
import io.github.ensgijs.nbt.tag.IntArrayTag;
import io.github.ensgijs.nbt.tag.IntTag;
import io.github.ensgijs.nbt.tag.ListTag;
import io.github.ensgijs.nbt.tag.LongArrayTag;
import io.github.ensgijs.nbt.tag.LongTag;
import io.github.ensgijs.nbt.tag.NumberTag;
import io.github.ensgijs.nbt.tag.Tag;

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
	public Optional<Tag<?>> get(Tag<?> tag) {
		if (tag instanceof ListTag<?> listTag) {
			int actualIndex = (index < 0 ? listTag.size() + index : index);
			if (0 <= actualIndex && actualIndex < listTag.size())
				return Optional.of(listTag.get(actualIndex));
			return Optional.empty();
		}
		if (tag instanceof ArrayTag<?> listTag) {
			int actualIndex = (index < 0 ? listTag.length() + index : index);
			if (0 <= actualIndex && actualIndex < listTag.length()) {
				return Optional.of(switch (listTag) {
					case ByteArrayTag byteArrayTag -> new ByteTag(byteArrayTag.getValue()[actualIndex]);
					case IntArrayTag intArrayTag -> new IntTag(intArrayTag.getValue()[actualIndex]);
					case LongArrayTag longArrayTag -> new LongTag(longArrayTag.getValue()[actualIndex]);
					default -> throw new AssertionError();
				});
			}
			return Optional.empty();
		}
		return Optional.empty();
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public void set(Tag<?> tag, Tag<?> value) {
		if (tag instanceof ListTag<?> listTag) {
			int actualIndex = (index < 0 ? listTag.size() + index : index);
			if (0 <= actualIndex && actualIndex < listTag.size())
				((ListTag<Tag<?>>) listTag).set(actualIndex, (Tag<?>) listTag.getTypeClass().cast(value));
		}
		if (tag instanceof ArrayTag<?> listTag) {
			int actualIndex = (index < 0 ? listTag.length() + index : index);
			if (0 <= actualIndex && actualIndex < listTag.length()) {
				switch (listTag) {
					case ByteArrayTag byteArrayTag -> byteArrayTag.getValue()[actualIndex] = ((NumberTag<?>) value).asByte();
					case IntArrayTag intArrayTag -> intArrayTag.getValue()[actualIndex] = ((NumberTag<?>) value).asInt();
					case LongArrayTag longArrayTag -> longArrayTag.getValue()[actualIndex] = ((NumberTag<?>) value).asLong();
					default -> throw new AssertionError();
				}
			}
		}
	}
	
}
