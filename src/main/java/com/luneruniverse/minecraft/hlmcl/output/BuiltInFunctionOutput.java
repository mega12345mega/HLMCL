package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Identifier;

public class BuiltInFunctionOutput implements CallableOutput {
	
	public static BuiltInFunctionOutput load(DatapackOutput datapack, String path) throws IOException {
		String initialContents;
		try (InputStream in = InternalFunctionOutput.class.getClassLoader().getResourceAsStream(
				"data/hlmcl/function/" + path + ".mcfunction")) {
			initialContents = new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
		
		List<String> lines = new ArrayList<>(Arrays.asList(initialContents.replace("\r", "").split("\n", -1)));
		lines.removeIf(line -> line.isEmpty() || line.startsWith("#"));
		String contents = String.join("\n", lines);
		
		return new BuiltInFunctionOutput(datapack, path, contents);
	}
	
	private final DatapackOutput datapack;
	private final String path;
	private final String contents;
	
	public BuiltInFunctionOutput(DatapackOutput datapack, String path, String contents) {
		this.datapack = datapack;
		this.path = path;
		this.contents = contents;
	}
	
	@Override
	public DatapackOutput getDatapack() {
		return datapack;
	}
	
	@Override
	public Identifier getIdentifier() {
		return new Identifier("hlmcl", path);
	}
	
	@Override
	public boolean isHashed() {
		return false;
	}
	
	public void write(DatapackWriter writer) throws IOException {
		writer.writeFunction(getIdentifier(), false, contents);
	}
	
}
