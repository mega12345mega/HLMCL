package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidBlockStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidCodeNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.BranchType;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxBlockStmtNode extends SyntaxStmtNode<ValidBlockStmtNode> {
	
	private final SyntaxCodeNode code;
	
	public SyntaxBlockStmtNode(ParserRuleContext ctx, SyntaxCodeNode code) {
		super(ctx);
		this.code = code;
	}
	
	@Override
	public String getName() {
		return "block_stmt";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, code.toTree());
	}
	
	@Override
	public ValidBlockStmtNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidCodeNode code = this.code.validate(problems, state.copyAndBranch(BranchType.WILL_EXECUTE));
		if (code == null)
			return null;
		
		return new ValidBlockStmtNode(this, state, code);
	}
	
}
