package com.luneruniverse.minecraft.hlmcl.cli;

import java.io.PrintWriter;
import java.nio.file.Path;

import picocli.CommandLine;
import picocli.CommandLine.IParameterExceptionHandler;
import picocli.CommandLine.Model.OptionSpec;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.TypeConversionException;
import picocli.CommandLine.UnmatchedArgumentException;

public class ParameterExceptionHandler implements IParameterExceptionHandler {
	
	@Override
	public int handleParseException(ParameterException ex, String[] args) throws Exception {
		CommandLine cmd = ex.getCommandLine();
		PrintWriter writer = (args.length == 0 ? cmd.getOut() : cmd.getErr());
		
		if (args.length == 0) {
			writer.println("High Level Minecraft Language (HLMCL) Compiler");
			cmd.printVersionHelp(writer, cmd.getColorScheme().ansi());
			writer.println();
			writer.println("Source: https://github.com/mega12345mega/HLMCL");
			writer.println("Documentation: https://mega12345mega.github.io/HLMCL/");
			writer.println();
		} else {
			String msg = ex.getMessage();
			
			if (ex.getCause() instanceof TypeConversionException) {
				String prefix;
				if (ex.getArgSpec().isOption())
					prefix = "Invalid value for option '" + ((OptionSpec) ex.getArgSpec()).longestName() + "': ";
				else
					prefix = "Invalid value for parameter '" + ex.getArgSpec().paramLabel() + "': ";
				
				if (Path.class.isAssignableFrom(ex.getArgSpec().type()))
					msg = prefix + "'" + ex.getValue() + "' is not a valid path";
				else
					msg = prefix + msg.substring(msg.indexOf(':') + 2);
			}
			
			writer.println(cmd.getColorScheme().errorText(msg));
			UnmatchedArgumentException.printSuggestions(ex, writer);
		}
		writer.print(cmd.getHelp().fullSynopsis());
		writer.println("Use --help for more information");
		
		return cmd.getCommandSpec().exitCodeOnInvalidInput();
	}
	
}
