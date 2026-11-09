package com.luneruniverse.minecraft.hlmcl.nodes.syntax.macro;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.macro.ValidConcatMacroNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.macro.ValidMacroNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxConcatMacroNode extends SyntaxMacroNode<ValidConcatMacroNode> {
	
	private final List<SyntaxMacroNode<?>> macros;
	
	public SyntaxConcatMacroNode(ParserRuleContext ctx, List<SyntaxMacroNode<?>> macros) {
		super(ctx);
		this.macros = macros;
	}
	
	@Override
	public String getName() {
		return "concat_macro";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, macros.stream().map(SyntaxNode::toTree).toList());
	}
	
	@Override
	public ValidConcatMacroNode validate(ProblemList problems, Pointer<FunctionState> state) {
		boolean valid = true;
		List<ValidMacroNode> macros = new ArrayList<>();
		
		for (SyntaxMacroNode<?> syntaxMacro : this.macros) {
			ValidMacroNode macro = syntaxMacro.validate(problems, state);
			macros.add(macro);
			valid &= (macro != null);
		}
		
		if (!valid)
			return null;
		
		return new ValidConcatMacroNode(this, state.get(), macros);
	}
	
}
