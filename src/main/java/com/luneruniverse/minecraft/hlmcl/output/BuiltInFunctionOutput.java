package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BuiltInFunctionOutput {
	
	public static BuiltInFunctionOutput load(String path) throws IOException {
		String initialContents;
		try (InputStream in = InternalFunctionOutput.class.getClassLoader().getResourceAsStream(
				"data/hlmcl/function/" + path + ".mcfunction")) {
			initialContents = new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
		
		List<String> lines = new ArrayList<>(Arrays.asList(initialContents.replace("\r", "").split("\n", -1)));
		lines.removeIf(line -> line.isEmpty() || line.startsWith("#"));
		String contents = String.join("\n", lines);
		
		return new BuiltInFunctionOutput(path, contents);
	}
	
	private final String path;
	private final String contents;
	
	public BuiltInFunctionOutput(String path, String contents) {
		this.path = path;
		this.contents = contents;
	}
	
	public String getPath() {
		return path;
	}
	
	public String getContents() {
		return contents;
	}
	
	public void write(Path directory) throws IOException {
		Path fullPath = directory.resolve("data/hlmcl/function/" + path + ".mcfunction");
		Files.createDirectories(fullPath.getParent());
		Files.writeString(fullPath, contents);
	}
	
}
