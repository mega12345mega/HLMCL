package com.luneruniverse.minecraft.hlmcl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import javax.swing.JFrame;

import org.antlr.v4.gui.TreeViewer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonSyntaxException;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxRootNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidRootNode;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemErrorListener;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class HLMCL {
	
	public static void main(String[] args) throws IOException {
		if (args.length < 4) {
			System.out.print("""
					Usage: <file to compile> <datapack directory> <description json> <namespace> [flags...]
					Flags:
						--simplify=(true|false)
					""");
			return;
		}
		
		Path file = Path.of(args[0]);
		if (!Files.exists(file)) {
			System.out.println("File doesn't exist: " + file);
			return;
		}
		String code = Files.readString(file);
		
		Path directory = Path.of(args[1]);
		if (!Files.exists(directory))
			Files.createDirectories(directory);
		
		JsonElement description;
		try {
			description = new Gson().fromJson(args[2], JsonElement.class);
		} catch (JsonSyntaxException e) {
			System.out.println("Invalid json: " + args[2]);
			return;
		}
		
		String namespace = args[3];
		if (!namespace.matches("[a-z0-9_.-]+") || namespace.equals(".") || namespace.equals("..")) {
			System.out.println("Invalid namespace: " + namespace);
			return;
		}
		if (namespace.equals("hlmcl")) {
			System.out.println("Reserved namespace: " + namespace);
			return;
		}
		
		HLMCLOptions.Builder options = HLMCLOptions.builder().withNamespace(namespace);
		
		for (int i = 4; i < args.length; i++) {
			String arg = args[i];
			int equalsIndex = arg.indexOf('=');
			
			String flag;
			String value;
			
			if (equalsIndex == -1) {
				flag = arg;
				value = null;
			} else {
				flag = arg.substring(0, equalsIndex);
				value = arg.substring(equalsIndex + 1);
			}
			
			switch (flag) {
				case "--simplify" -> {
					if (value == null) {
						System.out.println("Missing value for --simplify");
						return;
					}
					if (!value.equals("true") && !value.equals("false")) {
						System.out.println("Invalid value for --simplify: " + value);
						return;
					}
					
					options.withSimplify(value.equals("true"));
				}
				default -> {
					System.out.println("Unknown flag: " + flag);
					return;
				}
			}
		}
		
		HLMCL hlmcl = new HLMCL(code, options.build());
		
		if (!hlmcl.compile()) {
			System.err.println(hlmcl.getNiceProblemsString());
			return;
		}
		
		hlmcl.writeDatapack(directory, description);
	}
	
	private final Code code;
	private final HLMCLOptions options;
	private final ProblemList problems;
	
	private HLMCLParser.RootContext rootCtx;
	private SyntaxRootNode syntaxRootNode;
	private ValidRootNode validRootNode;
	private ValidRootNode simplifiedRootNode;
	private DatapackOutput datapack;
	
	public HLMCL(String code, HLMCLOptions options) {
		this.code = new Code(code);
		this.options = options;
		this.problems = new ProblemList(this.code);
	}
	
	public boolean hasProblems() {
		return !problems.isEmpty();
	}
	
	public String getNiceProblemsString() {
		return problems.toNiceString();
	}
	
	public boolean antlrParse() {
		if (rootCtx != null)
			return true;
		if (!problems.isEmpty())
			return false;
		
		HLMCLLexer lexer = new HLMCLLexer(CharStreams.fromString(code.getCode()));
		HLMCLParser parser = new HLMCLParser(new CommonTokenStream(lexer));
		
		ProblemErrorListener errorListener = new ProblemErrorListener(problems);
		lexer.removeErrorListeners();
		lexer.addErrorListener(errorListener);
		parser.removeErrorListeners();
		parser.addErrorListener(errorListener);
		
		HLMCLParser.RootContext rootCtx = parser.root();
		
		if (!problems.isEmpty())
			return false;
		
		this.rootCtx = rootCtx;
		return true;
	}
	
	public void showAntlrTree() {
		if (!antlrParse())
			return;
		
		JFrame frame = new JFrame("ANTLR Tree");
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.add(new TreeViewer(Arrays.asList(HLMCLParser.ruleNames), rootCtx));
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}
	
	public boolean hlmclParse() {
		if (syntaxRootNode != null)
			return true;
		if (!antlrParse() || !problems.isEmpty())
			return false;
		
		SyntaxRootNode rootNode = new AntlrVisitor(problems).visitRoot(rootCtx);
		
		if (!problems.isEmpty())
			return false;
		
		syntaxRootNode = rootNode;
		return true;
	}
	
	public boolean validate() {
		if (validRootNode != null)
			return true;
		if (!hlmclParse() || !problems.isEmpty())
			return false;
		
		ValidRootNode rootNode = syntaxRootNode.validate(problems, new Pointer<>(new FunctionState()));
		if (rootNode == null && problems.isEmpty())
			problems.addProblem(rootCtx, "Failed to validate for an unknown reason");
		
		if (!problems.isEmpty())
			return false;
		
		validRootNode = rootNode;
		return true;
	}
	
	public boolean simplify() {
		if (simplifiedRootNode != null)
			return true;
		if (!validate() || !problems.isEmpty())
			return false;
		
		if (!options.simplify()) {
			simplifiedRootNode = validRootNode;
			return true;
		}
		
		simplifiedRootNode = validRootNode.simplify();
		return true;
	}
	
	public boolean compile() {
		if (datapack != null)
			return true;
		if (!simplify() || !problems.isEmpty())
			return false;
		
		datapack = new DatapackOutput(options.namespace());
		FunctionOutput function = datapack.getFunctionBundle("main").getEntry();
		function.printInternalFunction("entrypoint_setup");
		simplifiedRootNode.compileTo(function);
		function.printInternalFunction("entrypoint_cleanup");
		
		return true;
	}
	
	public void writeDatapack(Path directory, JsonElement description) throws IOException {
		if (datapack == null)
			throw new IllegalStateException("Must compile datapack before writing it");
		
		datapack.write(directory, description);
	}
	
}
