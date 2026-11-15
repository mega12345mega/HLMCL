package com.luneruniverse.minecraft.hlmcl.nodes.referencemacrotype;

import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.output.MacroOutput;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;

public class PlainTextReferenceMacroType extends ReferenceMacroType {
	
	public static final PlainTextReferenceMacroType INSTANCE = new PlainTextReferenceMacroType();
	
	private PlainTextReferenceMacroType() {}
	
	@Override
	public String toString() {
		return "ptext";
	}
	
	@Override
	public boolean validate(ProblemList problems, ValidExprNode<?> expr) {
		return true;
	}
	
	@Override
	public void compileUnresolvedTo(MacroOutput macro, ValidExprNode<?> expr) {
		macro.append("{storage:\"hlmcl:data\",nbt:\"");
		macro.appendStackReference(expr);
		macro.append("\",plain:1b}");
	}
	
}
