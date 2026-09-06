package com.luneruniverse.minecraft.hlmcl;

public class MCFFile {
	
	private final ProblemList problems;
	private final StringBuilder builder;
	
	public MCFFile(ProblemList problems) {
		this.problems = problems;
		this.builder = new StringBuilder();
	}
	
	public ProblemList getProblems() {
		return problems;
	}
	
	public void println(String line) {
		builder.append(line);
		builder.append('\n');
	}
	
	public String getContents() {
		return builder.toString();
	}
	
}
