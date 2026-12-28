package com.luneruniverse.minecraft.hlmcl.output;

import java.io.IOException;
import java.util.function.Consumer;

import com.luneruniverse.minecraft.hlmcl.Identifier;

public class FunctionOutput implements CallableOutput {
	
	private final FunctionBundleOutput bundle;
	private final String path;
	private final boolean hashed;
	private final StringBuilder builder;
	private MacroOutput macro;
	
	public FunctionOutput(FunctionBundleOutput bundle, String path, boolean hashed) {
		this.bundle = bundle;
		this.path = path;
		this.hashed = hashed;
		this.builder = new StringBuilder();
		this.macro = null;
	}
	
	@Override
	public DatapackOutput getDatapack() {
		return bundle.getDatapack();
	}
	
	public FunctionBundleOutput getBundle() {
		return bundle;
	}
	
	public String getPath() {
		return path;
	}
	
	@Override
	public Identifier getIdentifier() {
		return new Identifier(bundle.getDatapack().getNamespace(), path);
	}
	
	@Override
	public boolean isHashed() {
		return hashed;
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
		
		boolean inlining = macro.canInline();
		
		for (Consumer<FunctionOutput> setup : macro.getSetup(inlining))
			setup.accept(this);
		
		if (inlining) {
			println(macro.getContents());
			
			for (Consumer<FunctionOutput> cleanup : macro.getCleanup())
				cleanup.accept(this);
			
			return;
		}
		
		for (int i = macro.getNumArgs() - 1; i >= 0; i--) {
			int stackIndex = -1;
			for (int firstArgAfter : macro.getFirstArgsAfterInternalStackReferences().reversed()) {
				if (firstArgAfter <= i)
					break;
				stackIndex--;
			}
			
			println("data modify storage hlmcl:data temp." + i + " set from storage hlmcl:data stack[" + stackIndex + "]");
			println("data remove storage hlmcl:data stack[" + stackIndex + "]");
		}
		
		FunctionOutput helper = bundle.newHelper();
		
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
	
	public void write(DatapackWriter writer) throws IOException {
		writer.writeFunction(getIdentifier(), hashed, builder.toString());
	}
	
}
