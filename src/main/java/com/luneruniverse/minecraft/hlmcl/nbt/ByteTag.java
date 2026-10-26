package com.luneruniverse.minecraft.hlmcl.nbt;

import java.math.BigDecimal;

public final class ByteTag extends NumberTag {
	
	private byte value;
	
	public ByteTag(byte value) {
		this.value = value;
	}
	public ByteTag(boolean value) {
		this(value ? (byte) 1 : (byte) 0);
	}
	public ByteTag() {
		this((byte) 0);
	}
	
	public void setValue(byte value) {
		this.value = value;
	}
	
	public byte getValue() {
		return value;
	}
	
	public boolean asBoolean() {
		return value != 0;
	}
	
	@Override
	public Number getNumber() {
		return value;
	}
	
	@Override
	public BigDecimal asBigDecimal() {
		return BigDecimal.valueOf(value);
	}
	
	@Override
	public ByteTag copy() {
		return new ByteTag(value);
	}
	
	@Override
	public int hashCode() {
		return Byte.hashCode(value);
	}
	
	@Override
	public boolean equals(Object obj) {
		return obj instanceof ByteTag byteTag && value == byteTag.value;
	}
	
	@Override
	public String toString(SNBTForm form) {
		return value + "b";
	}
	
}
