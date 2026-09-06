package com.luneruniverse.minecraft.hlmcl;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

public class ProblemList {
	
	private final Code code;
	private final List<Problem> problems;
	
	public ProblemList(Code code) {
		this.code = code;
		this.problems = new ArrayList<>();
	}
	
	public void addProblem(Problem problem) {
		problems.add(problem);
	}
	
	public void addProblem(int startIndex, int endIndex, String msg, Throwable cause) {
		addProblem(new Problem(code.getPosFromIndex(startIndex), code.getPosFromIndex(endIndex), msg, cause));
	}
	public void addProblem(int startIndex, int endIndex, String msg) {
		addProblem(new Problem(code.getPosFromIndex(startIndex), code.getPosFromIndex(endIndex), msg));
	}
	
	public void addProblem(int startLine, int startColumn, int endLine, int endColumn, String msg, Throwable cause) {
		addProblem(new Problem(code.getPosFromLineColumn(startLine, startColumn), code.getPosFromLineColumn(endLine, endColumn), msg, cause));
	}
	public void addProblem(int startLine, int startColumn, int endLine, int endColumn, String msg) {
		addProblem(new Problem(code.getPosFromLineColumn(startLine, startColumn), code.getPosFromLineColumn(endLine, endColumn), msg));
	}
	
	public void addProblem(ParserRuleContext ctx, String msg, Throwable cause) {
		checkCtx(ctx);
		addProblem(new Problem(code.getPosFromTokenStart(ctx.getStart()), code.getPosFromTokenEnd(ctx.getStop()), msg, cause));
	}
	public void addProblem(ParserRuleContext ctx, String msg) {
		checkCtx(ctx);
		addProblem(new Problem(code.getPosFromTokenStart(ctx.getStart()), code.getPosFromTokenEnd(ctx.getStop()), msg));
	}
	private void checkCtx(ParserRuleContext ctx) {
		if (ctx.getStart() == null || ctx.getStop() == null || ctx.getStart().getTokenIndex() > ctx.getStop().getTokenIndex())
			throw new IllegalArgumentException("Problem must cover at least 1 specific token");
	}
	
	public boolean isEmpty() {
		return problems.isEmpty();
	}
	
	public String toNiceString() {
		StringBuilder builder = new StringBuilder();
		
		for (Problem problem : problems) {
			if (!builder.isEmpty())
				builder.append('\n');
			builder.append(problem.toNiceString(code));
		}
		
		return builder.toString();
	}
	
}
