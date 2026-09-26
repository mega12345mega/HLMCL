package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.luneruniverse.minecraft.hlmcl.Identifier;
import com.luneruniverse.minecraft.hlmcl.Util;

public class DatapackOutput {
	
	private final String namespace;
	private final Map<String, InternalFunctionOutput> internalFunctions;
	private final Map<String, FunctionBundleOutput> functions;
	private final Map<Identifier, FunctionTagOutput> functionTags;
	
	public DatapackOutput(String namespace) {
		this.namespace = namespace;
		this.internalFunctions = new HashMap<>();
		this.functions = new HashMap<>();
		this.functionTags = new HashMap<>();
	}
	
	public String getNamespace() {
		return namespace;
	}
	
	public InternalFunctionOutput getInternalFunction(String name) {
		if (internalFunctions.containsKey(name))
			return internalFunctions.get(name);
		
		InternalFunctionOutput function;
		try {
			function = InternalFunctionOutput.load(name);
		} catch (IOException e) {
			throw new RuntimeException("Failed to load internal function: " + name, e);
		}
		
		internalFunctions.put(name, function);
		
		for (String include : function.getIncludes())
			getInternalFunction(include).require();
		
		return function;
	}
	
	public FunctionBundleOutput getFunctionBundle(String name) {
		return functions.computeIfAbsent(name, key -> new FunctionBundleOutput(this, name));
	}
	
	public FunctionTagOutput getFunctionTag(Identifier id) {
		return functionTags.computeIfAbsent(id, key -> new FunctionTagOutput(id));
	}
	
	public void write(Path directory, JsonElement descriptionJson) throws IOException {
		JsonObject mcmetaJson = new JsonObject();
		JsonObject packJson = new JsonObject();
		mcmetaJson.add("pack", packJson);
		packJson.add("description", descriptionJson);
		packJson.addProperty("min_format", 120);
		packJson.addProperty("max_format", 120);
		Files.writeString(directory.resolve("pack.mcmeta"), mcmetaJson.toString());
		
		for (String resource : Util.resourceFolderListDeep("data/hlmcl/function")) {
			if (Path.of(resource).startsWith("internal"))
				continue;
			if (resource.endsWith(".mcfunction"))
				BuiltInFunctionOutput.load(resource.substring(0, resource.length() - ".mcfunction".length())).write(directory);
		}
		
		for (InternalFunctionOutput function : internalFunctions.values()) {
			if (function.isRequired())
				function.write(directory);
		}
		
		for (FunctionBundleOutput bundle : functions.values())
			bundle.write(directory);
		
		for (FunctionTagOutput functionTag : functionTags.values())
			functionTag.write(directory);
	}
	
}
