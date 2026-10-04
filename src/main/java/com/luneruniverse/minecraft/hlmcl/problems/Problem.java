package com.luneruniverse.minecraft.hlmcl.problems;

import com.luneruniverse.minecraft.hlmcl.Code;
import com.luneruniverse.minecraft.hlmcl.CodePosition;

public class Problem {
	
	private final ProblemLevel level;
	private final CodePosition startPos;
	private final CodePosition endPos;
	private final String msg;
	private final Throwable cause;
	
	public Problem(ProblemLevel level, CodePosition startPos, CodePosition endPos, String msg, Throwable cause) {
		if (startPos.index() >= endPos.index())
			throw new IllegalArgumentException("Problem must cover at least 1 character");
		
		this.level = level;
		this.startPos = startPos;
		this.endPos = endPos;
		this.msg = msg;
		this.cause = cause;
	}
	public Problem(ProblemLevel level, CodePosition startPos, CodePosition endPos, String msg) {
		this(level, startPos, endPos, msg, null);
	}
	
	public ProblemLevel getLevel() {
		return level;
	}
	
	public CodePosition getStartPos() {
		return startPos;
	}
	
	public CodePosition getEndPos() {
		return endPos;
	}
	
	public String getMsg() {
		return msg;
	}
	
	public Throwable getCause() {
		return cause;
	}
	
	public String toNiceString(Code code) {
		StringBuilder output = new StringBuilder();
		
		output.append(level.toColoredString());
		output.append(": ");
		
		output.append(msg);
		output.append('\n');
		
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
