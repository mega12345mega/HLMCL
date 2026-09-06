package com.luneruniverse.minecraft.hlmcl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JFrame;

import org.antlr.v4.gui.TreeViewer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import com.luneruniverse.minecraft.hlmcl.nodes.ExprStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.RootNode;

public class HLMCL {
	
	public static void main(String[] args) {
		Code code = new Code("5.0 + (2 * 3);");
		
		List<Problem> problems = new ArrayList<>();
		
		HLMCLLexer lexer = new HLMCLLexer(CharStreams.fromString(code.getCode()));
		HLMCLParser parser = new HLMCLParser(new CommonTokenStream(lexer));
		
		AntlrVisitor visitor = new AntlrVisitor(problems);
		RootNode root = visitor.visitRoot(parser.root());
		
		if (!problems.isEmpty()) {
			for (Problem problem : problems) {
				System.err.println(problem.toNiceString(code));
				System.err.println();
			}
			return;
		}
		
		System.out.println(root);
		
		MCFFile file = new MCFFile(problems);
		((ExprStmtNode) root.getCode().getStmts().get(0)).getExpr().compileTo(file);
		
		if (!problems.isEmpty()) {
			for (Problem problem : problems) {
				System.err.println(problem.toNiceString(code));
				System.err.println();
			}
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
