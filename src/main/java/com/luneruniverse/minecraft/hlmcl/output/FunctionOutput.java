package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FunctionOutput {
	
	private final DatapackOutput datapack;
	private final StringBuilder builder;
	
	public FunctionOutput(DatapackOutput datapack) {
		this.datapack = datapack;
		this.builder = new StringBuilder();
	}
	
	public DatapackOutput getDatapack() {
		return datapack;
	}
	
	public void println(String line) {
		builder.append(line);
		builder.append('\n');
	}
	
	public void printInternalFunction(String name) {
		InternalFunctionOutput function = datapack.getInternalFunction(name);
		
		if (function.isInline()) {
			println(function.getContents());
		} else {
			println("function hlmcl:internal/" + name);
			function.require();
		}
	}
	
	public void printNot() {
		println("execute store result storage hlmcl:data stack[-1] byte 1 run compute default integer {type:sub,left:1,right:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"}}");
	}
	
	public void printPopStack() {
		println("data remove storage hlmcl:data stack[-1]");
	}
	
	public void write(Path directory, String namespace, String name) throws IOException {
		Path path = directory.resolve("data", namespace, "function", name + ".mcfunction");
		Files.createDirectories(path.getParent());
		Files.writeString(path, builder.toString());
	}
	
}
