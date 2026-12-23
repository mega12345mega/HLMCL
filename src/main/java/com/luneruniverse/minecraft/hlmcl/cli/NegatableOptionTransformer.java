package com.luneruniverse.minecraft.hlmcl.cli;

import picocli.CommandLine.INegatableOptionTransformer;
import picocli.CommandLine.Model.CommandSpec;

public class NegatableOptionTransformer implements INegatableOptionTransformer {
	
	@Override
	public String makeNegative(String optionName, CommandSpec cmd) {
		if (optionName.startsWith("--"))
			return "--no-" + optionName.substring(2);
		return optionName.toUpperCase();
	}
	
	@Override
	public String makeSynopsis(String optionName, CommandSpec cmd) {
		if (optionName.startsWith("--"))
			return "--[no-]" + optionName.substring(2);
		return optionName;
	}
	
}
