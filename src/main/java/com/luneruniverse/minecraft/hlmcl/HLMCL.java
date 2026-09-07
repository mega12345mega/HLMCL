package com.luneruniverse.minecraft.hlmcl;

import java.util.Arrays;

import javax.swing.JFrame;

import org.antlr.v4.gui.TreeViewer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import com.luneruniverse.minecraft.hlmcl.nodes.ExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.ExprStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.RootNode;

public class HLMCL {
	
	public static void main(String[] args) {
		HLMCL hlmcl = new HLMCL("5 + (2 * 3);");
		hlmcl.showAntlrTree();
		
		if (!hlmcl.validate()) {
			System.err.println(hlmcl.getNiceProblemsString());
			return;
		}
		
		System.out.println(hlmcl.rootNode);
		
		ExprNode expr = ((ExprStmtNode) hlmcl.rootNode.getCode().getStmts().get(0)).getExpr();
		System.out.println(expr.preCompute());
		
		MCFFile file = new MCFFile(hlmcl.problems);
		expr.compileTo(file);
		
		if (hlmcl.hasProblems()) {
			System.err.println(hlmcl.getNiceProblemsString());
			return;
		}
		
		System.out.println(file.getContents());
	}
	
	private final Code code;
	private final ProblemList problems;
	
	private HLMCLParser.RootContext rootCtx;
	private RootNode rootNode;
	private boolean validated;
	
	public HLMCL(String code) {
		this.code = new Code(code);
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
		if (rootNode != null)
			return true;
		if (!antlrParse() || !problems.isEmpty())
			return false;
		
		RootNode rootNode = new AntlrVisitor(problems).visitRoot(rootCtx);
		
		if (!problems.isEmpty())
			return false;
		
		this.rootNode = rootNode;
		return true;
	}
	
	public boolean validate() {
		if (validated)
			return true;
		if (!hlmclParse() || !problems.isEmpty())
			return false;
		
		rootNode.validate(problems);
		
		if (!problems.isEmpty())
			return false;
		
		validated = true;
		return true;
	}
	
}
