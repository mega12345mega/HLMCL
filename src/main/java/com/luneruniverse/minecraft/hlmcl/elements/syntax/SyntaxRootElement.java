package com.luneruniverse.minecraft.hlmcl.elements.syntax;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.elements.valid.ValidRootElement;
import com.luneruniverse.minecraft.hlmcl.globals.GlobalList;
import com.luneruniverse.minecraft.hlmcl.globals.syntax.SyntaxGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.valid.ValidGlobal;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

public class SyntaxRootElement extends SyntaxElement<ValidRootElement, GlobalList> {
	
	private final List<SyntaxGlobal<?, ?>> globals;
	
	public SyntaxRootElement(ParserRuleContext ctx, List<SyntaxGlobal<?, ?>> globals) {
		super(ctx);
		this.globals = globals;
	}
	
	@Override
	public String toString() {
		return globals.stream().map(SyntaxGlobal::toString).reduce((a, b) -> a + "\n" + b).orElse("<empty root>");
	}
	
	@Override
	public ValidRootElement validate(ProblemList problems, GlobalList state) {
		boolean valid = true;
		for (SyntaxGlobal<?, ?> global : globals) {
			if (!global.getGlobal().addToList(state)) {
				problems.addProblem(global.getCtx(), "Duplicate global");
				valid = false;
			}
		}
		if (!valid)
			return null;
		
		List<ValidGlobal<?>> globals = this.globals.stream().<ValidGlobal<?>>map(global -> global.validate(problems, state)).toList();
		if (globals.stream().anyMatch(global -> global == null))
			return null;
		
		return new ValidRootElement(this, state, globals);
	}
	
}
