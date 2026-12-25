package com.luneruniverse.minecraft.hlmcl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenStream;

import com.google.gson.JsonElement;
import com.luneruniverse.minecraft.hlmcl.cli.NegatableOptionTransformer;
import com.luneruniverse.minecraft.hlmcl.cli.ParameterExceptionHandler;
import com.luneruniverse.minecraft.hlmcl.cli.RootCommand;
import com.luneruniverse.minecraft.hlmcl.elements.syntax.SyntaxRootElement;
import com.luneruniverse.minecraft.hlmcl.elements.valid.ValidRootElement;
import com.luneruniverse.minecraft.hlmcl.globals.GlobalList;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.IdentifierTransformer;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemErrorListener;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

import picocli.CommandLine;

public class HLMCL {
	
	public static void main(String[] args) throws IOException {
		new CommandLine(new RootCommand())
				.setNegatableOptionTransformer(new NegatableOptionTransformer())
				.setOverwrittenOptionsAllowed(true)
				.setParameterExceptionHandler(new ParameterExceptionHandler())
				.execute(args);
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
		
		byte[] md5 = Util.md5(code.getCode().getBytes(StandardCharsets.UTF_8));
		int programId = ((md5[0] & 0xFF) << 24) | ((md5[1] & 0xFF) << 16) | ((md5[2] & 0xFF) << 8) | (md5[3] & 0xFF);
		
		datapack = new DatapackOutput(options.namespace(), programId, new IdentifierTransformer(options.hashInternalPaths()));
		simplifiedRoot.compileTo(datapack);
		
		return true;
	}
	
	public void writeDatapack(Path directory, JsonElement description) throws IOException {
		if (datapack == null)
			throw new IllegalStateException("Must compile datapack before writing it");
		
		datapack.write(directory, description);
	}
	
}
