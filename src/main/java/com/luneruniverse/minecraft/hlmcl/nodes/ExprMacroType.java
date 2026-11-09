package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.QuoteType;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

public enum ExprMacroType {
	RAW("$", false, null),
	UNSAFE_RAW("$!", false, null),
	ESCAPE_ANY("$*", false, QuoteType.ANY),
	ESCAPE_DQ("$\"", false, QuoteType.DOUBLE),
	ESCAPE_SQ("$'", false, QuoteType.SINGLE),
	QUOTE_ANY("%*", true, QuoteType.ANY),
	QUOTE_DQ("%\"", true, QuoteType.DOUBLE),
	QUOTE_SQ("%'", true, QuoteType.SINGLE);
	
	public static ExprMacroType forPrefix(String prefix) {
		for (ExprMacroType type : values()) {
			if (type.getPrefix().equals(prefix))
				return type;
		}
		return null;
	}
	
	public static ExprMacroType parsePrefix(String prefix, boolean inString, ProblemList problems, ParserRuleContext ctx) {
		ExprMacroType type = forPrefix(prefix);
		if (type != null) {
			if (!inString && type == UNSAFE_RAW)
				problems.addError(ctx, "Unsafe raw macros only make sense within strings. Did you mean $(...)?");
			return type;
		}
		
		switch (prefix) {
			case "%" -> {
				problems.addError(ctx, "Quoted macros need a quote type; expected %*(...), %\"(...), or %'(...)");
				return QUOTE_ANY;
			}
			case "%!" -> {
				problems.addError(ctx, "Quoted macros do not have an unsafe mode and need a quote type; expected %*(...), %\"(...), or %'(...)");
				return QUOTE_ANY;
			}
			default -> throw new IllegalArgumentException("Very unusual macro prefix: " + prefix);
		}
	}
	
	private final String prefix;
	private final boolean hasQuotes;
	private final QuoteType quoteType;
	
	private ExprMacroType(String prefix, boolean hasQuotes, QuoteType quoteType) {
		this.prefix = prefix;
		this.hasQuotes = hasQuotes;
		this.quoteType = quoteType;
	}
	
	public String getPrefix() {
		return prefix;
	}
	
	public boolean hasQuotes() {
		return hasQuotes;
	}
	
	public QuoteType getQuoteType() {
		return quoteType;
	}
}
