package com.luneruniverse.minecraft.hlmcl.problems;

import java.util.BitSet;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.atn.ATNConfigSet;
import org.antlr.v4.runtime.dfa.DFA;

public class ProblemErrorListener extends BaseErrorListener {
	
	private final ProblemList problems;
	
	public ProblemErrorListener(ProblemList problems) {
		this.problems = problems;
	}
	
	@Override
	public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine, String msg, RecognitionException e) {
		problems.addProblem(line, charPositionInLine, 1, msg, e);
	}
	
	@Override
	public void reportAmbiguity(Parser recognizer, DFA dfa, int startIndex, int stopIndex, boolean exact, BitSet ambigAlts, ATNConfigSet configs) {
		ParserRuleContext ctx = recognizer.getContext();
		if (ctx.getStop() == null)
			problems.addProblem(ctx.getStart().getLine(), ctx.getStart().getCharPositionInLine(), Math.max(1, ctx.getText().length()), "Ambiguous");
		else
			problems.addProblem(recognizer.getContext(), "Ambiguous");
	}
	
}
