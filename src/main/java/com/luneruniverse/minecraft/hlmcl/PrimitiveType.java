package com.luneruniverse.minecraft.hlmcl;

import java.util.EnumSet;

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
	BOOL(new ByteTag()),
	BYTE(new ByteTag()),
	SHORT(new ShortTag()),
	INT(new IntTag()),
	LONG(new LongTag()),
	FLOAT(new FloatTag()),
	DOUBLE(new DoubleTag()),
	STRING(new StringTag()),
	LIST(ListTag.createUnchecked(null)),
	BLIST(new ByteArrayTag()),
	ILIST(new IntArrayTag()),
	LLIST(new LongArrayTag()),
	COMPOUND(new CompoundTag());
	
	public static final EnumSet<PrimitiveType> LIKE_BOOL = EnumSet.of(BOOL);
	public static final EnumSet<PrimitiveType> LIKE_INT = EnumSet.of(BYTE, SHORT, INT, LONG);
	public static final EnumSet<PrimitiveType> LIKE_FLOAT = EnumSet.of(FLOAT, DOUBLE);
	public static final EnumSet<PrimitiveType> LIKE_STRING = EnumSet.of(STRING);
	public static final EnumSet<PrimitiveType> LIKE_LIST = EnumSet.of(LIST, BLIST, ILIST, LLIST);
	public static final EnumSet<PrimitiveType> LIKE_COMPOUND = EnumSet.of(COMPOUND);
	
	public static final EnumSet<PrimitiveType> NUMBER = EnumSet.of(BYTE, SHORT, INT, LONG, FLOAT, DOUBLE);
	public static final EnumSet<PrimitiveType> COMPLEX = EnumSet.of(LIST, BLIST, ILIST, LLIST, COMPOUND);
	
	public static PrimitiveType forTypeString(String type) {
		if (!type.toLowerCase().equals(type))
			return null;
		
		try {
			return valueOf(type.toUpperCase());
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
	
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
	
	private final Tag<?> defaultValue;
	
	private PrimitiveType(Tag<?> defaultValue) {
		this.defaultValue = defaultValue;
	}
	
	public String getTypeString() {
		return name().toLowerCase();
	}
	
	public String getNumberTypeString() {
		if (isNumber())
			return getTypeString();
		if (isLikeBool())
			return "byte";
		throw new IllegalStateException("No number type for " + this);
	}
	
	public boolean isDefaultValue(Tag<?> value) {
		return value.equals(defaultValue);
	}
	public Tag<?> newDefaultValue() {
		return defaultValue.clone();
	}
	
	public boolean isLikeBool() {
		return LIKE_BOOL.contains(this);
	}
	public boolean isLikeInt() {
		return LIKE_INT.contains(this);
	}
	public boolean isLikeFloat() {
		return LIKE_FLOAT.contains(this);
	}
	public boolean isLikeString() {
		return LIKE_STRING.contains(this);
	}
	public boolean isLikeList() {
		return LIKE_LIST.contains(this);
	}
	public boolean isLikeCompound() {
		return LIKE_COMPOUND.contains(this);
	}
	
	public boolean isNumber() {
		return NUMBER.contains(this);
	}
	public boolean isComplex() {
		return COMPLEX.contains(this);
	}
}
