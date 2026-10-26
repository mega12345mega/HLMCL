package com.luneruniverse.minecraft.hlmcl.nbt;

import java.math.BigDecimal;

public final class ShortTag extends NumberTag {
	
	private short value;
	
	public ShortTag(short value) {
		this.value = value;
	}
	public ShortTag() {
		this((short) 0);
	}
	
	public void setValue(short value) {
		this.value = value;
	}
	
	public short getValue() {
		return value;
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
	public ShortTag copy() {
		return new ShortTag(value);
	}
	
	@Override
	public int hashCode() {
		return Short.hashCode(value);
	}
	
	@Override
	public boolean equals(Object obj) {
		return obj instanceof ShortTag shortTag && value == shortTag.value;
	}
	
	@Override
	public String toString(SNBTForm form) {
		return value + "s";
	}
	
}
