package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.FormattingStyle;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.luneruniverse.minecraft.hlmcl.Identifier;

public class DatapackWriter {
	
	private static final Gson GSON = new GsonBuilder().setFormattingStyle(FormattingStyle.PRETTY.withIndent("\t")).create();
	
	private Path directory;
	private final IdentifierTransformer idTransformer;
	
	public DatapackWriter(Path directory, IdentifierTransformer idTransformer) {
		this.directory = directory;
		this.idTransformer = idTransformer;
	}
	
	public void writePackMcMeta(JsonObject contents) throws IOException {
		Files.writeString(directory.resolve("pack.mcmeta"), GSON.toJson(contents));
	}
	
	public void writeFunction(Identifier id, boolean hash, String contents) throws IOException {
		String transformedPath = idTransformer.transform(id.path(), hash);
		Path path = directory.resolve("data", id.namespace(), "function", transformedPath + ".mcfunction");
		
		if (!id.path().equals(transformedPath))
			contents = "# .hlmcl/from: " + id.path() + "\n" + contents;
		
		Files.createDirectories(path.getParent());
		Files.writeString(path, contents);
	}
	
	public void writeFunctionTag(Identifier id, boolean hash, JsonObject contents) throws IOException {
		String transformedPath = idTransformer.transform(id.path(), hash);
		Path path = directory.resolve("data", id.namespace(), "tags", "function", transformedPath + ".json");
		
		if (!id.path().equals(transformedPath)) {
			JsonObject hlmclJson = new JsonObject();
			hlmclJson.addProperty("from", id.path());
			
			JsonObject newContents = new JsonObject();
			newContents.add(".hlmcl", hlmclJson);
			contents.asMap().forEach(newContents::add);
			contents = newContents;
		}
		
		Files.createDirectories(path.getParent());
		Files.writeString(path, GSON.toJson(contents));
	}
	
}
