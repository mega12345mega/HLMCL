package com.luneruniverse.minecraft.hlmcl.nodes.syntax.macro;

import java.util.Collections;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.macro.ValidConstantMacroNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxLiteralMacroNode extends SyntaxMacroNode<ValidConstantMacroNode> {
	
	private final String value;
	
	public SyntaxLiteralMacroNode(ParserRuleContext ctx, String value) {
		super(ctx);
		this.value = value;
	}
	
	@Override
	public Tree toTree() {
		return Tree.builder("literal_macro")
				.attr("value", value)
				.build();
	}
	
	@Override
	public ValidConstantMacroNode validate(ProblemList problems, Pointer<FunctionState> state) {
		return new ValidConstantMacroNode(this, state.get(), Collections.emptyList(), value, value);
	}
	
}
