package com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidListEntriesPathElementNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxListEntriesPathElementNode extends SyntaxPathElementNode<ValidListEntriesPathElementNode> {
	
	public SyntaxListEntriesPathElementNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
	@Override
	public String getName() {
		return "list_entries_path_element";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this);
	}
	
	@Override
	public ValidListEntriesPathElementNode validate(ProblemList problems, Pointer<FunctionState> state) {
		return new ValidListEntriesPathElementNode(this, state.get());
	}
	
}
