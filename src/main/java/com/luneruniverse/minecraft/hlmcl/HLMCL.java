package com.luneruniverse.minecraft.hlmcl;

import java.util.Arrays;

import javax.swing.JFrame;

import org.antlr.v4.gui.TreeViewer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import com.luneruniverse.minecraft.hlmcl.HLMCLParser.RootContext;
import com.luneruniverse.minecraft.hlmcl.nodes.ExprStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.RootNode;

public class HLMCL {
	
	public static void main(String[] args) {
		Code code = new Code("5 + (2 * 3);");
		
		ProblemList problems = new ProblemList(code);
		
		HLMCLLexer lexer = new HLMCLLexer(CharStreams.fromString(code.getCode()));
		HLMCLParser parser = new HLMCLParser(new CommonTokenStream(lexer));
		
		ProblemErrorListener errorListener = new ProblemErrorListener(problems);
		lexer.removeErrorListeners();
		lexer.addErrorListener(errorListener);
		parser.removeErrorListeners();
		parser.addErrorListener(errorListener);
		
		RootContext rootCtx = parser.root();
		
		if (!problems.isEmpty()) {
			System.err.println(problems.toNiceString());
			return;
		}
		
		RootNode rootNode = new AntlrVisitor(problems).visitRoot(rootCtx);
		
		if (!problems.isEmpty()) {
			System.err.println(problems.toNiceString());
			return;
		}
		
		rootNode.validate(problems);
		
		if (!problems.isEmpty()) {
			System.err.println(problems.toNiceString());
			return;
		}
		
		System.out.println(rootNode);
		
		MCFFile file = new MCFFile(problems);
		((ExprStmtNode) rootNode.getCode().getStmts().get(0)).getExpr().compileTo(file);
		
		if (!problems.isEmpty()) {
			System.err.println(problems.toNiceString());
			return;
		}
		
		System.out.println(file.getContents());
		
		JFrame frame = new JFrame("AST");
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.add(new TreeViewer(Arrays.asList(HLMCLParser.ruleNames), parser.root()));
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}
	
}
