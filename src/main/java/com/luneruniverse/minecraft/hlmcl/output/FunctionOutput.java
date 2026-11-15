package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class FunctionOutput implements CallableOutput {
	
	private final FunctionBundleOutput bundle;
	private final String path;
	private final StringBuilder builder;
	private MacroOutput macro;
	
	public FunctionOutput(FunctionBundleOutput bundle, String path) {
		this.bundle = bundle;
		this.path = path;
		this.builder = new StringBuilder();
		this.macro = null;
	}
	
	public FunctionBundleOutput getBundle() {
		return bundle;
	}
	
	public String getPath() {
		return path;
	}
	
	@Override
	public String getIdentifier() {
		return bundle.getDatapack().getNamespace() + ":" + path;
	}
	
	public void println(String line) {
		if (macro != null)
			throw new IllegalStateException("In macro mode");
		
		builder.append(line);
		if (line.endsWith("\\"))
			builder.append(" \\\n\n");
		else
			builder.append('\n');
	}
	
	public void pushRawMacro() {
		if (macro != null)
			throw new IllegalStateException("Already in macro mode");
		
		macro = MacroOutput.newRawOutput();
	}
	public void pushStringMacro(boolean singleQuoted) {
		if (macro != null)
			throw new IllegalStateException("Already in macro mode");
		
		macro = MacroOutput.newStringOutput(singleQuoted);
	}
	
	public MacroOutput getMacro() {
		if (macro == null)
			throw new IllegalStateException("Not in macro mode");
		
		return macro;
	}
	
	public void popMacro() {
		if (macro == null)
			throw new IllegalStateException("Not in macro mode");
		
		MacroOutput macro = this.macro;
		this.macro = null;
		
		for (Consumer<FunctionOutput> setup : macro.getExternalSetup())
			setup.accept(this);
		
		if (macro.canInline()) {
			for (BiConsumer<FunctionOutput, MacroOutput> setup : macro.getInternalSetup())
				setup.accept(this, macro);
			
			println(macro.getContents());
			
			for (Consumer<FunctionOutput> cleanup : macro.getCleanup())
				cleanup.accept(this);
			
			return;
		}
		
		for (int i = macro.getNumArgs() - 1; i >= 0; i--) {
			println("data modify storage hlmcl:data temp." + i + " set from storage hlmcl:data stack[-1]");
			printPopStack();
		}
		
		FunctionOutput helper = bundle.newHelper();
		
		for (BiConsumer<FunctionOutput, MacroOutput> setup : macro.getInternalSetup())
			setup.accept(helper, macro);
		
		helper.println(macro.getContents());
		
		println(helper.getCallString() + " with storage hlmcl:data temp");
		
		for (Consumer<FunctionOutput> cleanup : macro.getCleanup())
			cleanup.accept(this);
	}
	
	public void printInternalFunction(String name, String... args) {
		InternalFunctionOutput function = bundle.getDatapack().getInternalFunction(name);
		
		if (function.isInline()) {
			println(function.getContents(args));
		} else {
			println(function.getCallString(args));
			function.require();
		}
	}
	
	public void printHelperFunction(CallableOutput helper, String... args) {
		println(helper.getCallString(args));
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
