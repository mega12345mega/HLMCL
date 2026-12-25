package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FunctionBundleOutput {
	
	private final DatapackOutput datapack;
	private final String name;
	private final FunctionOutput entry;
	private final List<FunctionOutput> helpers;
	
	public FunctionBundleOutput(DatapackOutput datapack, String name, boolean hashed) {
		this.datapack = datapack;
		this.name = name;
		this.entry = new FunctionOutput(this, name, hashed);
		this.helpers = new ArrayList<>();
	}
	
	public DatapackOutput getDatapack() {
		return datapack;
	}
	
	public String getName() {
		return name;
	}
	
	public FunctionOutput getEntry() {
		return entry;
	}
	
	public FunctionOutput newHelper() {
		FunctionOutput function = new FunctionOutput(this, name + "/" + helpers.size(), true);
		helpers.add(function);
		return function;
	}
	
	public void write(DatapackWriter writer) throws IOException {
		entry.write(writer);
		
		for (FunctionOutput helper : helpers)
			helper.write(writer);
	}
	
}
