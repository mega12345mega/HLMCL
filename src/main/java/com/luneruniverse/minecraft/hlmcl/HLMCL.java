package com.luneruniverse.minecraft.hlmcl;

import java.util.Arrays;

import javax.swing.JFrame;

import org.antlr.v4.gui.TreeViewer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import com.luneruniverse.minecraft.hlmcl.nodes.RootNode;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemErrorListener;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

public class HLMCL {
	
	public static void main(String[] args) {
		HLMCL hlmcl = new HLMCL("""
				any value1 := 0;
				any value2 := 2.3;
				bool output := value1 = value2;
				float value2AsFloat := type:float(value2);
				""",
				HLMCLOptions.builder().build());
		
		if (!hlmcl.compile()) {
			System.err.println(hlmcl.getNiceProblemsString());
			return;
		}
		
		System.out.println(hlmcl.datapack.getFunction("main").getContents());
	}
	
	private final Code code;
	private final HLMCLOptions options;
	private final ProblemList problems;
	
	private HLMCLParser.RootContext rootCtx;
	private RootNode rootNode;
	private DatapackOutput datapack;
	private RootNode simplifiedRootNode;
	private boolean compiled;
	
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
		if (datapack != null)
			return true;
		if (!hlmclParse() || !problems.isEmpty())
			return false;
		
		DatapackOutput datapack = new DatapackOutput();
		rootNode.validate(problems, datapack, datapack.getFunction("main"));
		
		if (!problems.isEmpty())
			return false;
		
		this.datapack = datapack;
		return true;
	}
	
	public boolean simplify() {
		if (simplifiedRootNode != null)
			return true;
		if (!validate() || !problems.isEmpty())
			return false;
		
		if (!options.simplify()) {
			simplifiedRootNode = rootNode;
			return true;
		}
		
		simplifiedRootNode = rootNode.simplify(datapack, datapack.getFunction("main"));
		
		ProblemList testProblems = new ProblemList(code);
		DatapackOutput testDatapack = new DatapackOutput();
		simplifiedRootNode.validate(testProblems, testDatapack, testDatapack.getFunction("main"));
		if (!testProblems.isEmpty())
			throw new RuntimeException("Failed to validate simplified nodes");
		
		return true;
	}
	
	public boolean compile() {
		if (compiled)
			return true;
		if (!simplify() || !problems.isEmpty())
			return false;
		
		simplifiedRootNode.compileTo(problems, datapack, datapack.getFunction("main"));
		
		if (!problems.isEmpty())
			return false;
		
		compiled = true;
		return true;
	}
	
}
