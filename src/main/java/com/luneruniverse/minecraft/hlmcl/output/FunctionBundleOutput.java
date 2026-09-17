package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FunctionBundleOutput {
	
	private final DatapackOutput datapack;
	private final String name;
	private final FunctionOutput entry;
	private final List<FunctionOutput> helpers;
	
	public FunctionBundleOutput(DatapackOutput datapack, String name) {
		this.datapack = datapack;
		this.name = name;
		this.entry = new FunctionOutput(this, name);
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
		FunctionOutput function = new FunctionOutput(this, name + "/" + helpers.size());
		helpers.add(function);
		return function;
	}
	
	public void write(Path directory) throws IOException {
		entry.write(directory);
		
		for (FunctionOutput helper : helpers)
			helper.write(directory);
	}
	
}
