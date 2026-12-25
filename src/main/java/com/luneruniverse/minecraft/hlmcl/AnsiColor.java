package com.luneruniverse.minecraft.hlmcl;

public class AnsiColor {
	
	public static final String GREEN = "\u001B[0;32m";
	public static final String BLUE = "\u001B[0;34m";
	public static final String YELLOW = "\u001B[0;33m";
	public static final String RED = "\u001B[0;31m";
	
	public static final String PURPLE = "\u001B[0;35m";
	
	public static final String RESET = "\u001B[0m";
	
	public static String color(String color, String msg) {
		return color + msg + RESET;
	}
	
}
