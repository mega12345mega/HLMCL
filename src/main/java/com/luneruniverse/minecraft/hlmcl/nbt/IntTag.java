package com.luneruniverse.minecraft.hlmcl.nbt;

import java.math.BigDecimal;

public final class IntTag extends NumberTag {
	
	private int value;
	
	public IntTag(int value) {
		this.value = value;
	}
	public IntTag() {
		this(0);
	}
	
	public void setValue(int value) {
		this.value = value;
	}
	
	public int getValue() {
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
	public IntTag copy() {
		return new IntTag(value);
	}
	
	@Override
	public int hashCode() {
		return Integer.hashCode(value);
	}
	
	@Override
	public boolean equals(Object obj) {
		return obj instanceof IntTag intTag && value == intTag.value;
	}
	
	@Override
	public String toString(SNBTForm form) {
		return Integer.toString(value);
	}
	
}
