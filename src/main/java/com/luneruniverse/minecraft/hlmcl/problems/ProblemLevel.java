package com.luneruniverse.minecraft.hlmcl.problems;

import com.luneruniverse.minecraft.hlmcl.AnsiColor;

public enum ProblemLevel {
	INFO(AnsiColor.BLUE),
	WARNING(AnsiColor.YELLOW),
	ERROR(AnsiColor.RED);
	
	private final String color;
	
	private ProblemLevel(String color) {
		this.color = color;
	}
	
	public String toColoredString() {
		return AnsiColor.color(color, name());
	}
}
