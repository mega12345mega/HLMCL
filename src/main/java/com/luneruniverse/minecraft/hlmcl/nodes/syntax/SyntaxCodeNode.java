package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidCodeNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.LocalVarState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxCodeNode extends SyntaxNode<ValidCodeNode> {
	
	private final List<SyntaxStmtNode<?>> stmts;
	
	public SyntaxCodeNode(ParserRuleContext ctx, List<SyntaxStmtNode<?>> stmts) {
		super(ctx);
		this.stmts = stmts;
	}
	
	@Override
	public String getName() {
		return "code";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, stmts.stream().map(SyntaxNode::toTree).toList());
	}
	
	@Override
	public ValidCodeNode validate(ProblemList problems, Pointer<LocalVarState> state) {
		boolean valid = true;
		List<ValidStmtNode> stmts = new ArrayList<>();
		
		for (SyntaxStmtNode<?> syntaxStmt : this.stmts) {
			ValidStmtNode stmt = syntaxStmt.validate(problems, state);
			stmts.add(stmt);
			valid &= (stmt != null);
		}
		
		if (!valid)
			return null;
		
		return new ValidCodeNode(this, state, stmts);
	}
	
}
