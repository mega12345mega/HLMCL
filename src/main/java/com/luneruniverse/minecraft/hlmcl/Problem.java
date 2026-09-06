package com.luneruniverse.minecraft.hlmcl;

import org.antlr.v4.runtime.ParserRuleContext;

public class Problem {
	
	private final ParserRuleContext ctx;
	private final String msg;
	private final Throwable cause;
	
	public Problem(ParserRuleContext ctx, String msg, Throwable cause) {
		this.ctx = ctx;
		this.msg = msg;
		this.cause = cause;
		
		if (ctx.getStart() == null || ctx.getStop() == null || ctx.getStart().getTokenIndex() > ctx.getStop().getTokenIndex())
			throw new IllegalArgumentException("Problem must cover at least 1 specific token");
	}
	public Problem(ParserRuleContext ctx, String msg) {
		this(ctx, msg, null);
	}
	
	public ParserRuleContext getCtx() {
		return ctx;
	}
	
	public String getMsg() {
		return msg;
	}
	
	public Throwable getCause() {
		return cause;
	}
	
	public String toNiceString(Code code) {
		StringBuilder output = new StringBuilder();
		
		output.append(msg);
		output.append('\n');
		
		CodePosition startPos = code.getPosFromTokenStart(ctx.getStart());
		CodePosition endPos = code.getPosFromTokenEnd(ctx.getStop());
		int lineNumLength = Integer.toString(endPos.line()).length();
		
		int minColumn = startPos.column();
		int maxColumn = endPos.column();
		
		for (int lineNum = startPos.line(); lineNum <= endPos.line(); lineNum++) {
			String line = code.getLine(lineNum);
			
			if (lineNum != startPos.line())
				minColumn = Math.min(minColumn, line.length() - line.stripLeading().length());
			if (lineNum != endPos.line())
				maxColumn = Math.max(maxColumn, line.stripTrailing().length());
			
			output.append("Line ");
			
			String lineNumStr = Integer.toString(lineNum);
			output.append(lineNumStr);
			if (lineNumStr.length() < lineNumLength)
				output.append(" ".repeat(lineNumLength - lineNumStr.length()));
			
			output.append(": ");
			
			output.append(line);
			output.append('\n');
		}
		
		output.append(" ".repeat("Line : ".length() + lineNumLength + minColumn));
		output.append("^".repeat(maxColumn - minColumn));
		
		return output.toString();
	}
	
	public void throwMe() throws ProblemException {
		throw new ProblemException(msg, cause, this);
	}
	
}
