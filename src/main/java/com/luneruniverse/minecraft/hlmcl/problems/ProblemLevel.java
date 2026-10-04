package com.luneruniverse.minecraft.hlmcl.problems;

public enum ProblemLevel {
	INFO(ProblemLevel.BLUE),
	WARNING(ProblemLevel.YELLOW),
	ERROR(ProblemLevel.RED);
	
	private static final String BLUE = "\u001B[0;34m";
	private static final String YELLOW = "\u001B[0;33m";
	private static final String RED = "\u001B[0;31m";
	private static final String RESET = "\u001B[0m";
	
	private final String color;
	
	private ProblemLevel(String color) {
		this.color = color;
	}
	
	public String toColoredString() {
		return color + name() + RESET;
	}
}
