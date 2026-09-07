package com.luneruniverse.minecraft.hlmcl;

import java.util.Arrays;

import org.antlr.v4.runtime.Token;

public class Code {
	
	private final String code;
	private final String[] lines;
	private final int[] lineCharIndices;
	
	public Code(String code) {
		this.code = code.replace("\r", "").replace("\t", "    ");
		this.lines = this.code.split("\n", -1);
		this.lineCharIndices = new int[this.lines.length];
		
		int lineCharIndex = 0;
		for (int i = 0; i < lines.length; i++) {
			lineCharIndices[i] = lineCharIndex;
			lineCharIndex += lines[i].length() + 1;
		}
	}
	
	public String getCode() {
		return code;
	}
	
	public String[] getLines() {
		return lines;
	}
	
	public String getLine(int line) {
		return lines[line - 1];
	}
	
	public CodePosition getPosFromIndex(int index) {
		int line = Arrays.binarySearch(lineCharIndices, index);
		if (line >= 0)
			return new CodePosition(this, index, line + 1, 0);
		line = -(line + 1);
		return new CodePosition(this, index, line, index - lineCharIndices[line - 1]);
	}
	
	public CodePosition getPosFromLineColumn(int line, int column) {
		return new CodePosition(this, lineCharIndices[line - 1] + column, line, column);
	}
	
	public CodePosition getPosFromLineColumnOffset(int line, int column, int offset) {
		return getPosFromIndex(getPosFromLineColumn(line, column).index() + offset);
	}
	
	public CodePosition getPosFromTokenStart(Token token) {
		return getPosFromLineColumn(token.getLine(), token.getCharPositionInLine());
	}
	
	public CodePosition getPosFromTokenEnd(Token token) {
		return getPosFromLineColumnOffset(token.getLine(), token.getCharPositionInLine(), token.getText().length());
	}
	
}
