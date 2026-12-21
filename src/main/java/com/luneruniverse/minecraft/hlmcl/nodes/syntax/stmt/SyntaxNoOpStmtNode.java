package com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt.ValidNoOpStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxNoOpStmtNode extends SyntaxStmtNode<ValidNoOpStmtNode> {
	
	public SyntaxNoOpStmtNode(ParserRuleContext ctx) {
		super(ctx);
	}
	
	@Override
	public Tree toTree() {
		return Tree.builder("no_op_stmt").build();
	}
	
	@Override
	public ValidNoOpStmtNode validate(ProblemList problems, Pointer<FunctionState> state) {
		return new ValidNoOpStmtNode(this, state.get());
	}
	
}
