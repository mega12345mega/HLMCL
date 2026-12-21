package com.luneruniverse.minecraft.hlmcl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenStream;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonSyntaxException;
import com.luneruniverse.minecraft.hlmcl.elements.syntax.SyntaxRootElement;
import com.luneruniverse.minecraft.hlmcl.elements.valid.ValidRootElement;
import com.luneruniverse.minecraft.hlmcl.globals.GlobalList;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemErrorListener;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

public class HLMCL {
	
	public static void main(String[] args) throws IOException {
		if (args.length < 4) {
			System.out.print("""
					Usage: <file to compile> <datapack directory> <description json> <namespace> [flags...]
					Flags:
						--simplify=(true|false)
						--print-tokens=(true|false)
						--print-antlr-tree=(true|false)
						--print-syntax-tree=(true|false)
						--print-valid-tree=(true|false)
						--print-simplified-tree=(true|false)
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
				case "--simplify", "--print-tokens", "--print-antlr-tree", "--print-syntax-tree", "--print-valid-tree", "--print-simplified-tree" -> {
					if (value == null) {
						System.out.println("Missing value for " + flag);
						return;
					}
					if (!value.equals("true") && !value.equals("false")) {
						System.out.println("Invalid value for " + flag + ": " + value);
						return;
					}
					
					boolean valueBool = value.equals("true");
					switch (flag) {
						case "--simplify" -> options.withSimplify(valueBool);
						case "--print-tokens" -> options.withPrintTokens(valueBool);
						case "--print-antlr-tree" -> options.withPrintAntlrTree(valueBool);
						case "--print-syntax-tree" -> options.withPrintSyntaxTree(valueBool);
						case "--print-valid-tree" -> options.withPrintValidTree(valueBool);
						case "--print-simplified-tree" -> options.withPrintSimplifiedTree(valueBool);
					}
				}
				default -> {
					System.out.println("Unknown flag: " + flag);
					return;
				}
			}
		}
		
		HLMCL hlmcl = new HLMCL(code, options.build());
		
		boolean compiled = hlmcl.compile();
		
		if (!hlmcl.getProblems().isEmpty())
			System.out.println(hlmcl.getProblems().toNiceString());
		
		if (compiled)
			hlmcl.writeDatapack(directory, description);
	}
	
	private final Code code;
	private final HLMCLOptions options;
	private final ProblemList problems;
	
	private HLMCLParser.RootContext rootCtx;
	private SyntaxRootElement syntaxRoot;
	private ValidRootElement validRoot;
	private ValidRootElement simplifiedRoot;
	private DatapackOutput datapack;
	
	public HLMCL(String code, HLMCLOptions options) {
		this.code = new Code(code);
		this.options = options;
		this.problems = new ProblemList(this.code);
	}
	
	public ProblemList getProblems() {
		return problems;
	}
	
	public boolean antlrParse() {
		if (rootCtx != null)
			return true;
		if (problems.hasError())
			return false;
		
		ProblemErrorListener errorListener = new ProblemErrorListener(problems);
		
		HLMCLLexer lexer = new HLMCLLexer(CharStreams.fromString(code.getCode()));
		lexer.removeErrorListeners();
		lexer.addErrorListener(errorListener);
		
		TokenStream tokens = new CommonTokenStream(lexer);
		
		if (options.printTokens()) {
			int mark = tokens.mark();
			try {
				System.out.print("""
						##########
						# Tokens #
						##########
						""");
				int line = 0;
				while (true) {
					Token token = tokens.LT(1);
					
					boolean newLine = (line < token.getLine());
					for (; line < token.getLine(); line++) {
						System.out.println();
						System.out.print(line + 1);
						System.out.print(":");
					}
					if (newLine)
						System.out.print(" ".repeat(token.getCharPositionInLine()));
					
					System.out.print(" ");
					System.out.print(lexer.getVocabulary().getSymbolicName(token.getType()));
					
					if (token.getType() == -1)
						break;
					tokens.consume();
				}
				System.out.println();
				System.out.println();
			} finally {
				tokens.seek(0);
				tokens.release(mark);
			}
		}
		
		HLMCLParser parser = new HLMCLParser(tokens);
		parser.removeErrorListeners();
		parser.addErrorListener(errorListener);
		
		HLMCLParser.RootContext rootCtx = parser.root();
		
		if (options.printAntlrTree()) {
			System.out.print("""
					##############
					# ANTLR Tree #
					##############
					
					""");
			System.out.println(Tree.fromAntlr(rootCtx, lexer.getVocabulary(), parser.getRuleNames()));
			System.out.println();
		}
		
		if (problems.hasError())
			return false;
		
		this.rootCtx = rootCtx;
		return true;
	}
	
	public boolean hlmclParse() {
		if (syntaxRoot != null)
			return true;
		if (!antlrParse() || problems.hasError())
			return false;
		
		SyntaxRootElement root = new AntlrVisitor(problems).visitRoot(rootCtx);
		
		if (options.printSyntaxTree()) {
			System.out.print("""
					###############
					# Syntax Tree #
					###############
					
					""");
			System.out.println(root);
			System.out.println();
		}
		
		if (problems.hasError())
			return false;
		
		syntaxRoot = root;
		return true;
	}
	
	public boolean validate() {
		if (validRoot != null)
			return true;
		if (!hlmclParse() || problems.hasError())
			return false;
		
		ValidRootElement root = syntaxRoot.validate(problems, new GlobalList());
		if (root == null && !problems.hasError())
			problems.addError(rootCtx, "Failed to validate for an unknown reason");
		
		if (options.printValidTree() && root != null) {
			System.out.print("""
					##############
					# Valid Tree #
					##############
					
					""");
			System.out.println(root);
			System.out.println();
		}
		
		if (problems.hasError())
			return false;
		
		validRoot = root;
		return true;
	}
	
	public boolean simplify() {
		if (simplifiedRoot != null)
			return true;
		if (!validate() || problems.hasError())
			return false;
		
		if (!options.simplify()) {
			simplifiedRoot = validRoot;
			return true;
		}
		
		simplifiedRoot = validRoot.simplify();
		
		if (options.printSimplifiedTree()) {
			System.out.print("""
					###################
					# Simplified Tree #
					###################
					
					""");
			System.out.println(simplifiedRoot);
			System.out.println();
		}
		
		return true;
	}
	
	public boolean compile() {
		if (datapack != null)
			return true;
		if (!simplify() || problems.hasError())
			return false;
		
		datapack = new DatapackOutput(options.namespace());
		simplifiedRoot.compileTo(datapack);
		
		return true;
	}
	
	public void writeDatapack(Path directory, JsonElement description) throws IOException {
		if (datapack == null)
			throw new IllegalStateException("Must compile datapack before writing it");
		
		datapack.write(directory, description);
	}
	
}
