package com.luneruniverse.minecraft.hlmcl.nbt;

import java.math.BigDecimal;

public final class LongTag extends NumberTag {
	
	private long value;
	
	public LongTag(long value) {
		this.value = value;
	}
	public LongTag() {
		this(0L);
	}
	
	public void setValue(long value) {
		this.value = value;
	}
	
	public long getValue() {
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
	public LongTag copy() {
		return new LongTag(value);
	}
	
	@Override
	public int hashCode() {
		return Long.hashCode(value);
	}
	
	@Override
	public boolean equals(Object obj) {
		return obj instanceof LongTag longTag && value == longTag.value;
	}
	
	@Override
	public String toString(SNBTForm form) {
		return value + "L";
	}
	
}
