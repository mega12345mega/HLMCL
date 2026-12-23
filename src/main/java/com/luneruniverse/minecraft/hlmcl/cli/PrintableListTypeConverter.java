package com.luneruniverse.minecraft.hlmcl.cli;

import java.util.EnumSet;

import com.luneruniverse.minecraft.hlmcl.cli.PrintableListTypeConverter.PrintableList;

import picocli.CommandLine.ITypeConverter;
import picocli.CommandLine.TypeConversionException;

public class PrintableListTypeConverter implements ITypeConverter<PrintableList> {
	
	// Must hide collection to allow overriding
	// See https://github.com/remkop/picocli/issues/521
	public record PrintableList(EnumSet<Printable> set) {}
	
	@Override
	public PrintableList convert(String value) throws Exception {
		if (value.equals("all"))
			return new PrintableList(EnumSet.allOf(Printable.class));
		
		EnumSet<Printable> output = EnumSet.noneOf(Printable.class);
		
		for (char c : value.toCharArray()) {
			output.add(switch (c) {
				case 't' -> Printable.TOKENS;
				case 'a' -> Printable.ANTLR_TREE;
				case 's' -> Printable.SYNTAX_TREE;
				case 'v' -> Printable.VALID_TREE;
				case 'z' -> Printable.SIMPLIFIED_TREE;
				default -> throw new TypeConversionException("'" + c + "' is not an option");
			});
		}
		
		return new PrintableList(output);
	}
	
}
