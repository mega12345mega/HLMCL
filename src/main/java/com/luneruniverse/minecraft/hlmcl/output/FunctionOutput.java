package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FunctionOutput {
	
	private final FunctionBundleOutput bundle;
	private final String path;
	private final StringBuilder builder;
	
	public FunctionOutput(FunctionBundleOutput bundle, String path) {
		this.bundle = bundle;
		this.path = path;
		this.builder = new StringBuilder();
	}
	
	public FunctionBundleOutput getBundle() {
		return bundle;
	}
	
	public String getPath() {
		return path;
	}
	
	public void println(String line) {
		builder.append(line);
		builder.append('\n');
	}
	
	public void printInternalFunction(String name) {
		InternalFunctionOutput function = bundle.getDatapack().getInternalFunction(name);
		
		if (function.isInline()) {
			println(function.getContents());
		} else {
			println("function hlmcl:internal/" + name);
			function.require();
		}
	}
	
	public void printHelperFunction(FunctionOutput helper) {
		println("function " + bundle.getDatapack().getNamespace() + ":" + helper.getPath());
	}
	
	public void printNot() {
		println("execute store result storage hlmcl:data stack[-1] byte 1 run compute default integer {type:sub,left:1,right:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}}");
	}
	
	public void printPopStack() {
		println("data remove storage hlmcl:data stack[-1]");
	}
	
	public void write(Path directory) throws IOException {
		Path path = directory.resolve("data", bundle.getDatapack().getNamespace(), "function", this.path + ".mcfunction");
		Files.createDirectories(path.getParent());
		Files.writeString(path, builder.toString());
	}
	
}
