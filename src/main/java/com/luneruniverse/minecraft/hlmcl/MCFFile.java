package com.luneruniverse.minecraft.hlmcl;

import java.util.List;

public class MCFFile {
	
	private final List<Problem> problems;
	private final StringBuilder builder;
	
	public MCFFile(List<Problem> problems) {
		this.problems = problems;
		this.builder = new StringBuilder();
	}
	
	public void addProblem(Problem problem) {
		problems.add(problem);
	}
	
	public void println(String line) {
		builder.append(line);
		builder.append('\n');
	}
	
	public String getContents() {
		return builder.toString();
	}
	
}
