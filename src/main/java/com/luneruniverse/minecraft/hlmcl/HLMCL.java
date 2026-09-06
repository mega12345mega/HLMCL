package com.luneruniverse.minecraft.hlmcl;

import java.util.Arrays;

import javax.swing.JFrame;

import org.antlr.v4.gui.TreeViewer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import com.luneruniverse.minecraft.hlmcl.nodes.ExprStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.RootNode;

public class HLMCL {
	
	public static void main(String[] args) {
		String code = "5.0 + (2 * 3);";
		HLMCLLexer lexer = new HLMCLLexer(CharStreams.fromString(code));
		HLMCLParser parser = new HLMCLParser(new CommonTokenStream(lexer));
		
		AntlrVisitor visitor = new AntlrVisitor();
		RootNode root = visitor.visitRoot(parser.root());
		System.out.println(root);
		
		MCFFile file = new MCFFile();
		((ExprStmtNode) root.getCode().getStmts().get(0)).getExpr().compileTo(file);
		System.out.println(file.getContents());
		
		JFrame frame = new JFrame("AST");
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.add(new TreeViewer(Arrays.asList(HLMCLParser.ruleNames), parser.root()));
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}
	
}
