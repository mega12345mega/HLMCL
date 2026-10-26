package com.luneruniverse.minecraft.hlmcl.nbt;

import java.math.BigDecimal;

public final class DoubleTag extends NumberTag {
	
	private double value;
	
	public DoubleTag(double value) {
		this.value = value;
	}
	public DoubleTag() {
		this(0d);
	}
	
	public void setValue(double value) {
		this.value = value;
	}
	
	public double getValue() {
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
	public DoubleTag copy() {
		return new DoubleTag(value);
	}
	
	@Override
	public int hashCode() {
		return Double.hashCode(value);
	}
	
	@Override
	public boolean equals(Object obj) {
		return obj instanceof DoubleTag doubleTag && value == doubleTag.value;
	}
	
	@Override
	public String toString(SNBTForm form) {
		return value + "d";
	}
	
}
