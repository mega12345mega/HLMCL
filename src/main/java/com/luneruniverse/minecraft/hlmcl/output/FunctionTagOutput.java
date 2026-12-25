package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.luneruniverse.minecraft.hlmcl.Identifier;

public class FunctionTagOutput implements CallableOutput {
	
	private final DatapackOutput datapack;
	private final Identifier id;
	private final List<Identifier> functions;
	
	public FunctionTagOutput(DatapackOutput datapack, Identifier id) {
		this.datapack = datapack;
		this.id = id;
		this.functions = new ArrayList<>();
	}
	
	@Override
	public DatapackOutput getDatapack() {
		return datapack;
	}
	
	@Override
	public boolean isTag() {
		return true;
	}
	
	@Override
	public Identifier getIdentifier() {
		return id;
	}
	
	@Override
	public boolean isHashed() {
		return false;
	}
	
	public void add(Identifier function, boolean hashed) {
		functions.add(datapack.getIdTransformer().transform(function, hashed));
	}
	public void add(CallableOutput function) {
		add(function.getIdentifier(), function.isHashed());
	}
	
	public void write(DatapackWriter writer) throws IOException {
		JsonObject tagJson = new JsonObject();
		JsonArray valuesJson = new JsonArray();
		tagJson.add("values", valuesJson);
		for (Identifier function : functions)
			valuesJson.add(function.toString());
		writer.writeFunctionTag(id, false, tagJson);
	}
	
}
