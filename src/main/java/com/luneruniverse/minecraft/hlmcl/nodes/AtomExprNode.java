package com.luneruniverse.minecraft.hlmcl.nodes;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.MCFFile;
import com.luneruniverse.minecraft.hlmcl.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.ProblemList;

public class AtomExprNode extends ExprNode {
	
	private final AtomNode atom;
	
	public AtomExprNode(ParserRuleContext context, AtomNode atom) {
		super(context);
		this.atom = atom;
	}
	
	public AtomNode getAtom() {
		return atom;
	}
	
	@Override
	public void validate(ProblemList problems) {
		atom.validate(problems);
	}
	
	@Override
	public PrimitiveType getType() {
		return atom.getType();
	}
	
	@Override
	public void compileTo(MCFFile file) {
		atom.compileTo(file);
	}
	
	@Override
	public String toString() {
		return "(atom_expr " + atom + ")";
	}
	
}
