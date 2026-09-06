package com.luneruniverse.minecraft.hlmcl;

@SuppressWarnings("serial")
public class ProblemException extends Exception {
	
	private final Problem problem;
	
	public ProblemException(String message, Throwable cause, Problem problem) {
		super(message, cause);
		this.problem = problem;
	}
	
	public Problem getProblem() {
		return problem;
	}
	
}
