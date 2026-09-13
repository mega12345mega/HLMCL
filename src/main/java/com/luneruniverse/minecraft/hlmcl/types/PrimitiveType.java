package com.luneruniverse.minecraft.hlmcl.types;

import java.util.EnumSet;

import io.github.ensgijs.nbt.tag.ByteArrayTag;
import io.github.ensgijs.nbt.tag.ByteTag;
import io.github.ensgijs.nbt.tag.CompoundTag;
import io.github.ensgijs.nbt.tag.DoubleTag;
import io.github.ensgijs.nbt.tag.FloatTag;
import io.github.ensgijs.nbt.tag.IntArrayTag;
import io.github.ensgijs.nbt.tag.IntTag;
import io.github.ensgijs.nbt.tag.ListTag;
import io.github.ensgijs.nbt.tag.LongArrayTag;
import io.github.ensgijs.nbt.tag.LongTag;
import io.github.ensgijs.nbt.tag.ShortTag;
import io.github.ensgijs.nbt.tag.StringTag;
import io.github.ensgijs.nbt.tag.Tag;

public enum PrimitiveType implements Type {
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
	public static final EnumSet<PrimitiveType> SMALL_NUMBER = EnumSet.of(BYTE, SHORT, INT, FLOAT);
	public static final EnumSet<PrimitiveType> BIG_NUMBER = EnumSet.of(LONG, DOUBLE);
	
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
	
	private final Tag<?> defaultTag;
	
	private PrimitiveType(Tag<?> defaultTag) {
		this.defaultTag = defaultTag;
	}
	
	@Override
	public String getTypeString() {
		return name().toLowerCase();
	}
	
	@Override
	public boolean isAny() {
		return false;
	}
	
	@Override
	public PrimitiveType asPrimitive() {
		return this;
	}
	
	@Override
	public boolean isSuperSetOf(Type type) {
		return this == type;
	}
	
	public String getNumberTypeString() {
		if (isLikeBool())
			return "byte";
		if (isNumber())
			return getTypeString();
		throw new IllegalStateException("No number type for " + this);
	}
	
	public String getShortComputeTypeString() {
		if (isLikeBool() || isLikeInt())
			return "int";
		if (isLikeFloat())
			return "float";
		throw new IllegalStateException("No compute type for " + this);
	}
	
	public String getLongComputeTypeString() {
		if (isLikeBool() || isLikeInt())
			return "integer";
		if (isLikeFloat())
			return "float";
		throw new IllegalStateException("No compute type for " + this);
	}
	
	public boolean isDefaultTag(Tag<?> tag) {
		return tag.equals(defaultTag);
	}
	public Tag<?> newDefaultTag() {
		return defaultTag.clone();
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
	public boolean isSmallNumber() {
		return SMALL_NUMBER.contains(this);
	}
	public boolean isBigNumber() {
		return BIG_NUMBER.contains(this);
	}
	
	public boolean isComplex() {
		return COMPLEX.contains(this);
	}
	
	public Tag<?> newIntTag(int value) {
		if (!isLikeInt())
			throw new IllegalStateException("Not an int-like number");
		
		return switch (this) {
			case BYTE -> new ByteTag((byte) value);
			case SHORT -> new ShortTag((short) value);
			case INT -> new IntTag(value);
			case LONG -> new LongTag(value);
			default -> throw new AssertionError();
		};
	}
	
	public Tag<?> newFloatTag(float value) {
		if (!isLikeFloat())
			throw new IllegalStateException("Not an float-like number");
		
		return switch (this) {
			case FLOAT -> new FloatTag(value);
			case DOUBLE -> new DoubleTag(value);
			default -> throw new AssertionError();
		};
	}
}
