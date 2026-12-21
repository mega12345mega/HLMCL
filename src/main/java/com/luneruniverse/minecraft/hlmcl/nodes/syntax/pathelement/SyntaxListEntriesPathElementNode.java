package com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidListEntriesPathElementNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxListEntriesPathElementNode extends SyntaxPathElementNode<ValidListEntriesPathElementNode> {
	
	public SyntaxListEntriesPathElementNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
	@Override
	public Tree toTree() {
		return Tree.builder("list_entries_path_element").build();
	}
	
	@Override
	public ValidListEntriesPathElementNode validate(ProblemList problems, Pointer<FunctionState> state) {
		return new ValidListEntriesPathElementNode(this, state.get());
	}
	
}
