package com.luneruniverse.minecraft.hlmcl.nbt;

import java.math.BigDecimal;

public abstract sealed class NumberTag extends Tag implements Comparable<NumberTag> permits ByteTag, ShortTag, IntTag, LongTag, FloatTag, DoubleTag {
	
	public abstract Number getNumber();
	public abstract BigDecimal asBigDecimal();
	
	public byte asByte() {
		return getNumber().byteValue();
	}
	
	public short asShort() {
		return getNumber().shortValue();
	}
	
	public int asInt() {
		return getNumber().intValue();
	}
	
	public long asLong() {
		return getNumber().longValue();
	}
	
	public float asFloat() {
		return getNumber().floatValue();
	}
	
	public double asDouble() {
		return getNumber().doubleValue();
	}
	
	@Override
	public int compareTo(NumberTag other) {
		return asBigDecimal().compareTo(other.asBigDecimal());
	}
	
}
