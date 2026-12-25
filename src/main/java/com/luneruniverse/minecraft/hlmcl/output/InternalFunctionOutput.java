package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;
import java.util.regex.Pattern;

import com.luneruniverse.minecraft.hlmcl.Identifier;

public class InternalFunctionOutput implements CallableOutput {
	
	private static String resolveFunction(String base, String function) {
		if (function.startsWith("./"))
			return base.substring(0, base.lastIndexOf("/") + 1) + function.substring(2);
		
		if (function.startsWith("/"))
			return function.substring(1);
		
		return base + "/" + function;
	}
	
	public static InternalFunctionOutput load(DatapackOutput datapack, String path) throws IOException {
		String initialContents;
		try (InputStream in = InternalFunctionOutput.class.getClassLoader().getResourceAsStream(
				"data/hlmcl/function/internal/" + path + ".mcfunction")) {
			initialContents = new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
		List<String> lines = new ArrayList<>(Arrays.asList(initialContents.replace("\r", "").split("\n", -1)));
		
		Pattern replacePattern = Pattern.compile("%([^%\\n]*)%");
		boolean inline = true;
		List<String> includes = new ArrayList<>();
		
		for (ListIterator<String> i = lines.listIterator(); i.hasNext();) {
			String line = i.next();
			
			if (line.startsWith("##")) {
				String[] parts = line.split("\\s+");
				
				switch (parts[1]) {
					case "inline" -> inline = Boolean.parseBoolean(parts[2]);
					case "include" -> includes.add(resolveFunction(path, parts[2]));
					default -> throw new RuntimeException("Unknown instruction: " + parts[1]);
				}
			}
			
			if (line.isEmpty() || line.startsWith("#")) {
				i.remove();
				continue;
			}
			
			i.set(replacePattern.matcher(line).replaceAll(match -> {
				String value = match.group(1);
				return "hlmcl:" + datapack.getIdTransformer().transform("internal/" + resolveFunction(path, value), true);
			}));
		}
		
		String contents = String.join("\n", lines);
		
		return new InternalFunctionOutput(datapack, path, inline, includes, contents);
	}
	
	private final DatapackOutput datapack;
	private final String path;
	private final boolean inline;
	private final List<String> includes;
	private final String contents;
	private boolean required;
	
	public InternalFunctionOutput(DatapackOutput datapack, String path, boolean inline, List<String> includes, String contents) {
		this.datapack = datapack;
		this.path = path;
		this.inline = inline;
		this.includes = includes;
		this.contents = contents;
	}
	
	@Override
	public DatapackOutput getDatapack() {
		return datapack;
	}
	
	public String getPath() {
		return path;
	}
	
	public boolean isInline() {
		return inline;
	}
	
	public List<String> getIncludes() {
		return includes;
	}
	
	public String getContents(String... args) {
		if (args.length != 0) {
			String[] lines = contents.split("\n");
			Pattern replacePattern = Pattern.compile("\\$\\(([0-9]+)\\)");
			
			for (int i = 0; i < lines.length; i++) {
				if (lines[i].startsWith("$")) {
					lines[i] = replacePattern.matcher(lines[i].substring(1)).replaceAll(match -> {
						int value = Integer.parseInt(match.group(1));
						if (value >= args.length)
							throw new IllegalArgumentException("Missing argument: " + value);
						return args[value];
					});
				}
			}
			
			return String.join("\n", lines);
		}
		
		return contents;
	}
	
	public void require() {
		required = true;
	}
	
	public boolean isRequired() {
		return required;
	}
	
	@Override
	public Identifier getIdentifier() {
		return new Identifier("hlmcl", "internal/" + path);
	}
	
	@Override
	public boolean isHashed() {
		return true;
	}
	
	public void write(DatapackWriter writer) throws IOException {
		writer.writeFunction(getIdentifier(), true, contents);
	}
	
}
