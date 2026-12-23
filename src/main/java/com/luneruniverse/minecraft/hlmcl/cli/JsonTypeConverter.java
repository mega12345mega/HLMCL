package com.luneruniverse.minecraft.hlmcl.cli;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import com.google.gson.Strictness;

import picocli.CommandLine.ITypeConverter;
import picocli.CommandLine.TypeConversionException;

public class JsonTypeConverter implements ITypeConverter<JsonElement> {
	
	private static final Gson LENIENT_GSON = new GsonBuilder().setStrictness(Strictness.LENIENT).create();
	
	@Override
	public JsonElement convert(String value) throws Exception {
		if (value.isEmpty())
			return new JsonPrimitive("");
		
		char firstChar = value.charAt(0);
		if (firstChar == '"' || firstChar == '[' || firstChar == '{') {
			try {
				return LENIENT_GSON.fromJson(value, JsonElement.class);
			} catch (JsonSyntaxException e) {
				throw new TypeConversionException("'" + value + "' is not valid JSON");
			}
		}
		
		return new JsonPrimitive(value);
	}
	
}
