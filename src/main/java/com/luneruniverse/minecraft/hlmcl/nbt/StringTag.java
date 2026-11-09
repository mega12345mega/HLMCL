package com.luneruniverse.minecraft.hlmcl.nbt;

import java.util.HexFormat;
import java.util.regex.Pattern;

import com.luneruniverse.minecraft.hlmcl.output.QuoteType;

public final class StringTag extends Tag {
	
	private static final Pattern UNQUOTED_PATTERN = Pattern.compile("[A-Za-z._]+[A-Za-z0-9._+-]*");
	private static final HexFormat HEX_FORMAT = HexFormat.of().withUpperCase();
	
	public static boolean isQuoteRequired(String str) {
		return str.equalsIgnoreCase("true") || str.equalsIgnoreCase("false") || !UNQUOTED_PATTERN.matcher(str).matches();
	}
	
	public static String quoteIfRequired(String str, QuoteType quoteType) {
		if (isQuoteRequired(str))
			return quote(str, quoteType);
		return str;
	}
	public static String quoteIfRequired(String str) {
		return quoteIfRequired(str, QuoteType.ANY);
	}
	
	public static String quote(String str, QuoteType quoteType) {
		StringBuilder builder = new StringBuilder(" ");
		
		for (char c : str.toCharArray()) {
			if (quoteType == QuoteType.ANY && (c == '"' || c == '\'')) {
				quoteType = (c == '"' ? QuoteType.SINGLE : QuoteType.DOUBLE);
				builder.append(c);
			} else if (quoteType != QuoteType.ANY && c == quoteType.getDefaultQuote()) {
				builder.append('\\');
				builder.append(c);
			} else {
				builder.append(switch (c) {
					case '\\' -> "\\\\";
					case '\b' -> "\\b";
					case '\t' -> "\\t";
					case '\n' -> "\\n";
					case '\f' -> "\\f";
					case '\r' -> "\\r";
					default -> {
						if (c < ' ')
							yield "\\x" + HEX_FORMAT.toHexDigits((byte) c);
						yield c;
					}
				});
			}
		}
		
		builder.setCharAt(0, quoteType.getDefaultQuote());
		builder.append(quoteType.getDefaultQuote());
		
		return builder.toString();
	}
	public static String quote(String str) {
		return quote(str, QuoteType.ANY);
	}
	
	public static String escape(String str, QuoteType quoteType) {
		String output = quote(str, quoteType);
		return output.substring(1, output.length() - 1);
	}
	
	private String value;
	
	public StringTag(String value) {
		this.value = value;
	}
	public StringTag() {
		this("");
	}
	
	public void setValue(String value) {
		this.value = value;
	}
	
	public String getValue() {
		return value;
	}
	
	@Override
	public StringTag copy() {
		return new StringTag(value);
	}
	
	@Override
	public int hashCode() {
		return value.hashCode();
	}
	
	@Override
	public boolean equals(Object obj) {
		return obj instanceof StringTag stringTag && value.equals(stringTag.value);
	}
	
	@Override
	public String toString(SNBTForm form) {
		return form == SNBTForm.MINIMIZED ? quoteIfRequired(value) : quote(value);
	}
	
}
