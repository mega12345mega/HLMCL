package com.luneruniverse.minecraft.hlmcl;

import java.util.Arrays;

import javax.swing.JFrame;

import org.antlr.v4.gui.TreeViewer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

public class HLMCL {
	
	public static void main(String[] args) {
		String code = "";
		HLMCLLexer lexer = new HLMCLLexer(CharStreams.fromString(code));
		HLMCLParser parser = new HLMCLParser(new CommonTokenStream(lexer));
		
		JFrame frame = new JFrame("AST");
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.add(new TreeViewer(Arrays.asList(HLMCLParser.ruleNames), parser.root()));
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}
	
}
