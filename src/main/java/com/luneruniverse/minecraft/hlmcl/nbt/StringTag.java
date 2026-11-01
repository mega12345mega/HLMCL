package com.luneruniverse.minecraft.hlmcl.nbt;

import java.util.HexFormat;
import java.util.regex.Pattern;

public final class StringTag extends Tag {
	
	private static final Pattern UNQUOTED_PATTERN = Pattern.compile("[A-Za-z._]+[A-Za-z0-9._+-]*");
	private static final HexFormat HEX_FORMAT = HexFormat.of().withUpperCase();
	
	public static boolean isQuoteRequired(String str) {
		return str.equalsIgnoreCase("true") || str.equalsIgnoreCase("false") || !UNQUOTED_PATTERN.matcher(str).matches();
	}
	
	public static String quoteIfRequired(String str) {
		if (isQuoteRequired(str))
			return quote(str);
		return str;
	}
	
	public static String quote(String str) {
		StringBuilder builder = new StringBuilder(" ");
		char quote = 0;
		
		for (char c : str.toCharArray()) {
			if (quote == 0 && (c == '"' || c == '\'')) {
				quote = (c == '"' ? '\'' : '"');
				builder.append(c);
			} else if (quote != 0 && c == quote) {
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
		
		if (quote == 0)
			quote = '"';
		builder.setCharAt(0, quote);
		builder.append(quote);
		
		return builder.toString();
	}
	
	/**
	 * Matches hlmcl:internal/stack/escape
	 */
	public static String escape(String str) {
		String output = quote("'" + str);
		return output.substring(2, output.length() - 1);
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
