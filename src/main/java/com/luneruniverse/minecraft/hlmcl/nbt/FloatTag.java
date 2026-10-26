package com.luneruniverse.minecraft.hlmcl.nbt;

import java.math.BigDecimal;

public final class FloatTag extends NumberTag {
	
	private float value;
	
	public FloatTag(float value) {
		this.value = value;
	}
	public FloatTag() {
		this(0f);
	}
	
	public void setValue(float value) {
		this.value = value;
	}
	
	public float getValue() {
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
	public FloatTag copy() {
		return new FloatTag(value);
	}
	
	@Override
	public int hashCode() {
		return Float.hashCode(value);
	}
	
	@Override
	public boolean equals(Object obj) {
		return obj instanceof FloatTag floatTag && value == floatTag.value;
	}
	
	@Override
	public String toString(SNBTForm form) {
		return value + "f";
	}
	
}
