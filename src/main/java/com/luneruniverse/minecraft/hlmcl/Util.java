package com.luneruniverse.minecraft.hlmcl;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import io.github.ensgijs.nbt.io.ParseException;
import io.github.ensgijs.nbt.io.TextNbtHelpers;
import io.github.ensgijs.nbt.io.TextNbtParser;
import io.github.ensgijs.nbt.tag.ByteTag;
import io.github.ensgijs.nbt.tag.DoubleTag;
import io.github.ensgijs.nbt.tag.FloatTag;
import io.github.ensgijs.nbt.tag.IntTag;
import io.github.ensgijs.nbt.tag.LongTag;
import io.github.ensgijs.nbt.tag.ShortTag;
import io.github.ensgijs.nbt.tag.StringTag;
import io.github.ensgijs.nbt.tag.Tag;

public class Util {
	
	public static Tag<?> fromSNBT(String snbt) throws ParseException {
		return new TextNbtParser(snbt).parse();
	}
	
	public static String toSNBT(Tag<?> tag) {
		return TextNbtHelpers.toTextNbt(tag, false, true);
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
