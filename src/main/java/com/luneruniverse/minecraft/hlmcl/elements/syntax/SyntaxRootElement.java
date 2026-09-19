package com.luneruniverse.minecraft.hlmcl.elements.syntax;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.elements.valid.ValidRootElement;
import com.luneruniverse.minecraft.hlmcl.globals.syntax.SyntaxGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.valid.ValidGlobal;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.DatapackState;

public class SyntaxRootElement extends SyntaxElement<ValidRootElement, DatapackState> {
	
	private final List<SyntaxGlobal<?>> globals;
	
	public SyntaxRootElement(ParserRuleContext ctx, List<SyntaxGlobal<?>> globals) {
		super(ctx);
		this.globals = globals;
	}
	
	@Override
	public String toString() {
		return globals.stream().map(SyntaxGlobal::toString).reduce((a, b) -> a + "\n" + b).orElse("<empty root>");
	}
	
	@Override
	public ValidRootElement validate(ProblemList problems, DatapackState state) {
		List<ValidGlobal> globals = this.globals.stream().<ValidGlobal>map(global -> global.validate(problems, state)).toList();
		if (globals.stream().anyMatch(global -> global == null))
			return null;
		
		return new ValidRootElement(this, state, globals);
	}
	
}
