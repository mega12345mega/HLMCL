package com.luneruniverse.minecraft.hlmcl;

import net.querz.nbt.tag.ByteArrayTag;
import net.querz.nbt.tag.ByteTag;
import net.querz.nbt.tag.CompoundTag;
import net.querz.nbt.tag.DoubleTag;
import net.querz.nbt.tag.FloatTag;
import net.querz.nbt.tag.IntArrayTag;
import net.querz.nbt.tag.IntTag;
import net.querz.nbt.tag.ListTag;
import net.querz.nbt.tag.LongArrayTag;
import net.querz.nbt.tag.LongTag;
import net.querz.nbt.tag.ShortTag;
import net.querz.nbt.tag.StringTag;
import net.querz.nbt.tag.Tag;

public enum PrimitiveType {
	BOOL,
	BYTE,
	SHORT,
	INT,
	LONG,
	FLOAT,
	DOUBLE,
	STRING,
	LIST,
	BLIST,
	ILIST,
	LLIST,
	COMPOUND;
	
	public static PrimitiveType forTag(Tag<?> tag) {
		return switch (tag.getID()) {
			case ByteTag.ID -> BYTE;
			case ShortTag.ID -> SHORT;
			case IntTag.ID -> INT;
			case LongTag.ID -> LONG;
			case FloatTag.ID -> FLOAT;
			case DoubleTag.ID -> DOUBLE;
			case StringTag.ID -> STRING;
			case ListTag.ID -> LIST;
			case ByteArrayTag.ID -> BLIST;
			case IntArrayTag.ID -> ILIST;
			case LongArrayTag.ID -> LLIST;
			case CompoundTag.ID -> COMPOUND;
			default -> throw new IllegalArgumentException("Unknown type: " + tag.getID());
		};
	}
}
