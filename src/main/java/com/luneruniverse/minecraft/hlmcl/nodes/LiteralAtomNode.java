package com.luneruniverse.minecraft.hlmcl.nodes;

import java.io.IOException;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.MCFFile;
import com.luneruniverse.minecraft.hlmcl.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.Problem;

import net.querz.nbt.io.SNBTUtil;
import net.querz.nbt.tag.Tag;

public class LiteralAtomNode extends AtomNode {
	
	private final PrimitiveType type;
	private final Tag<?> nbt;
	
	public LiteralAtomNode(ParserRuleContext context, PrimitiveType type, Tag<?> nbt) {
		super(context);
		this.type = type;
		this.nbt = nbt;
	}
	
	@Override
	public PrimitiveType getType() {
		return type;
	}
	
	@Override
	public void compileTo(MCFFile file) {
		try {
			file.println("data modify storage hlmcl:data stack append value " + SNBTUtil.toSNBT(nbt));
		} catch (IOException e) {
			// Impossible
			file.addProblem(new Problem(getContext(), "SNBT writer had an internal error", e));
		}
	}
	
	@Override
	public String toString() {
		return "literal_atom";
	}
	
}
