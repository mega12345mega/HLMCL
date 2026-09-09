package com.luneruniverse.minecraft.hlmcl;

import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import net.querz.nbt.io.SNBTUtil;
import net.querz.nbt.tag.ByteTag;
import net.querz.nbt.tag.DoubleTag;
import net.querz.nbt.tag.FloatTag;
import net.querz.nbt.tag.IntTag;
import net.querz.nbt.tag.LongTag;
import net.querz.nbt.tag.ShortTag;
import net.querz.nbt.tag.StringTag;
import net.querz.nbt.tag.Tag;

public class Util {
	
	public static String toSNBT(Tag<?> tag) {
		try {
			return SNBTUtil.toSNBT(tag);
		} catch (IOException e) {
			throw new RuntimeException("SNBT writer had an internal error", e);
		}
	}
	
	private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#", DecimalFormatSymbols.getInstance(Locale.ROOT));
	static {
		DECIMAL_FORMAT.setMaximumFractionDigits(15);
	}
	public static String toMacroString(Tag<?> tag) {
		return switch (tag) {
			case ByteTag byteTag -> String.valueOf(byteTag.asByte());
			case ShortTag byteTag -> String.valueOf(byteTag.asShort());
			case IntTag byteTag -> String.valueOf(byteTag.asInt());
			case LongTag byteTag -> String.valueOf(byteTag.asLong());
			case FloatTag byteTag -> DECIMAL_FORMAT.format(byteTag.asFloat());
			case DoubleTag byteTag -> DECIMAL_FORMAT.format(byteTag.asDouble());
			case StringTag stringTag -> stringTag.getValue();
			default -> toSNBT(tag);
		};
	}
	
}
