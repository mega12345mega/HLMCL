package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;
import java.util.regex.Pattern;

public class InternalFunctionOutput {
	
	public static InternalFunctionOutput load(String path) throws IOException {
		String initialContents;
		try (InputStream in = InternalFunctionOutput.class.getClassLoader().getResourceAsStream(
				"data/hlmcl/function/internal/" + path + ".mcfunction")) {
			initialContents = new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
		List<String> lines = new ArrayList<>(Arrays.asList(initialContents.replace("\r", "").split("\n", -1)));
		
		Pattern replacePattern = Pattern.compile("%(.*)%");
		List<String> includes = new ArrayList<>();
		
		for (ListIterator<String> i = lines.listIterator(); i.hasNext();) {
			String line = i.next();
			
			if (line.startsWith("##")) {
				String[] parts = line.split("\\s+");
				
				switch (parts[1]) {
					case "include" -> includes.add(path + "/" + parts[2]);
					default -> throw new RuntimeException("Unknown instruction: " + parts[1]);
				}
			}
			
			if (line.isEmpty() || line.startsWith("#")) {
				i.remove();
				continue;
			}
			
			i.set(replacePattern.matcher(line).replaceAll(match -> {
				String value = match.group(1);
				return "hlmcl:internal/" + path + "/" + value;
			}));
		}
		
		String contents = String.join("\n", lines);
		
		return new InternalFunctionOutput(includes, contents);
	}
	
	private final List<String> includes;
	private final String contents;
	private boolean required;
	
	public InternalFunctionOutput(List<String> includes, String contents) {
		this.includes = includes;
		this.contents = contents;
	}
	
	public List<String> getIncludes() {
		return includes;
	}
	
	public String getContents() {
		return contents;
	}
	
	public void require() {
		required = true;
	}
	
	public boolean isRequired() {
		return required;
	}
	
	public void write(Path directory, String path) throws IOException {
		Path fullPath = directory.resolve("data/hlmcl/function/internal/" + path + ".mcfunction");
		Files.createDirectories(fullPath.getParent());
		Files.writeString(fullPath, contents);
	}
	
}
