package com.luneruniverse.minecraft.hlmcl.problems;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

import com.luneruniverse.minecraft.hlmcl.Code;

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
	
	public void addProblem(ProblemLevel level, int startIndex, int endIndex, String msg, Throwable cause) {
		addProblem(new Problem(level, code.getPosFromIndex(startIndex), code.getPosFromIndex(endIndex), msg, cause));
	}
	public void addProblem(ProblemLevel level, int startIndex, int endIndex, String msg) {
		addProblem(new Problem(level, code.getPosFromIndex(startIndex), code.getPosFromIndex(endIndex), msg));
	}
	
	public void addProblem(ProblemLevel level, int line, int column, int length, String msg, Throwable cause) {
		addProblem(new Problem(level, code.getPosFromLineColumn(line, column), code.getPosFromLineColumnOffset(line, column, length), msg, cause));
	}
	public void addProblem(ProblemLevel level, int line, int column, int length, String msg) {
		addProblem(new Problem(level, code.getPosFromLineColumn(line, column), code.getPosFromLineColumnOffset(line, column, length), msg));
	}
	
	public void addProblem(ProblemLevel level, Token token, String msg, Throwable cause) {
		addProblem(new Problem(level, code.getPosFromTokenStart(token), code.getPosFromTokenEnd(token), msg, cause));
	}
	public void addProblem(ProblemLevel level, Token token, String msg) {
		addProblem(new Problem(level, code.getPosFromTokenStart(token), code.getPosFromTokenEnd(token), msg));
	}
	
	public void addProblem(ProblemLevel level, ParserRuleContext ctx, String msg, Throwable cause) {
		checkCtx(ctx);
		addProblem(new Problem(level, code.getPosFromTokenStart(ctx.getStart()), code.getPosFromTokenEnd(ctx.getStop()), msg, cause));
	}
	public void addProblem(ProblemLevel level, ParserRuleContext ctx, String msg) {
		checkCtx(ctx);
		addProblem(new Problem(level, code.getPosFromTokenStart(ctx.getStart()), code.getPosFromTokenEnd(ctx.getStop()), msg));
	}
	private void checkCtx(ParserRuleContext ctx) {
		if (ctx.getStart() == null || ctx.getStop() == null || ctx.getStart().getTokenIndex() > ctx.getStop().getTokenIndex())
			throw new IllegalArgumentException("Problem must cover at least 1 specific token");
	}
	
	public void addError(int startIndex, int endIndex, String msg, Throwable cause) {
		addProblem(ProblemLevel.ERROR, startIndex, endIndex, msg, cause);
	}
	public void addError(int startIndex, int endIndex, String msg) {
		addProblem(ProblemLevel.ERROR, startIndex, endIndex, msg);
	}
	
	public void addError(int line, int column, int length, String msg, Throwable cause) {
		addProblem(ProblemLevel.ERROR, line, column, length, msg, cause);
	}
	public void addError(int line, int column, int length, String msg) {
		addProblem(ProblemLevel.ERROR, line, column, length, msg);
	}
	
	public void addError(Token token, String msg, Throwable cause) {
		addProblem(ProblemLevel.ERROR, token, msg, cause);
	}
	public void addError(Token token, String msg) {
		addProblem(ProblemLevel.ERROR, token, msg);
	}
	
	public void addError(ParserRuleContext ctx, String msg, Throwable cause) {
		addProblem(ProblemLevel.ERROR, ctx, msg, cause);
	}
	public void addError(ParserRuleContext ctx, String msg) {
		addProblem(ProblemLevel.ERROR, ctx, msg);
	}
	
	public boolean isEmpty() {
		return problems.isEmpty();
	}
	public boolean hasAtLeast(ProblemLevel level) {
		return problems.stream().anyMatch(problem -> level.compareTo(problem.getLevel()) <= 0);
	}
	public boolean hasError() {
		return hasAtLeast(ProblemLevel.ERROR);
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
