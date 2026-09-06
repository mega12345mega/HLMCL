package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.MCFFile;
import com.luneruniverse.minecraft.hlmcl.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.ProblemList;

public class ParenAtomNode extends AtomNode {
	
	private final ExprNode expr;
	
	public ParenAtomNode(ParserRuleContext context, ExprNode expr) {
		super(context);
		this.expr = expr;
	}
	
	public ExprNode getExpr() {
		return expr;
	}
	
	@Override
	public void validate(ProblemList problems) {
		expr.validate(problems);
	}
	
	@Override
	public PrimitiveType getType() {
		return expr.getType();
	}
	
	@Override
	public void compileTo(MCFFile file) {
		expr.compileTo(file);
	}
	
	@Override
	public String toString() {
		return "(paren_atom " + expr + ")";
	}
	
}
