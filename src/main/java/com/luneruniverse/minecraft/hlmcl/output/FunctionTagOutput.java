package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.luneruniverse.minecraft.hlmcl.Identifier;

public class FunctionTagOutput {
	
	private final Identifier id;
	private final List<Identifier> functions;
	
	public FunctionTagOutput(Identifier id) {
		this.id = id;
		this.functions = new ArrayList<>();
	}
	
	public void add(Identifier function) {
		functions.add(function);
	}
	
	public void write(Path directory) throws IOException {
		JsonObject tagJson = new JsonObject();
		JsonArray valuesJson = new JsonArray();
		tagJson.add("values", valuesJson);
		for (Identifier function : functions)
			valuesJson.add(function.toString());
		
		Path path = directory.resolve("data", id.namespace(), "tags", "function", id.path() + ".json");
		Files.createDirectories(path.getParent());
		Files.writeString(path, tagJson.toString());
	}
	
}
