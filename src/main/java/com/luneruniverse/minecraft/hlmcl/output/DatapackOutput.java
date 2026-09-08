package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public class DatapackOutput {
	
	private final Map<String, InternalFunctionOutput> internalFunctions;
	private final Map<String, FunctionOutput> functions;
	
	public DatapackOutput() {
		internalFunctions = new HashMap<>();
		functions = new HashMap<>();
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
	
	public FunctionOutput getFunction(String name) {
		return functions.computeIfAbsent(name, key -> new FunctionOutput(this));
	}
	
	public void write(Path directory, JsonElement descriptionJson, String namespace) throws IOException {
		JsonObject mcmetaJson = new JsonObject();
		JsonObject packJson = new JsonObject();
		mcmetaJson.add("pack", packJson);
		packJson.add("description", descriptionJson);
		packJson.addProperty("min_format", 120);
		packJson.addProperty("max_format", 120);
		Files.writeString(directory.resolve("pack.mcmeta"), mcmetaJson.toString());
		
		for (Map.Entry<String, InternalFunctionOutput> function : internalFunctions.entrySet()) {
			if (function.getValue().isRequired())
				function.getValue().write(directory, function.getKey());
		}
		
		for (Map.Entry<String, FunctionOutput> function : functions.entrySet())
			function.getValue().write(directory, namespace, function.getKey());
	}
	
}
