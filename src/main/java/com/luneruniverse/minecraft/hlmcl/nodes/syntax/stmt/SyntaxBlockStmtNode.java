package com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt.ValidGroupStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt.ValidStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.BranchType;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxBlockStmtNode extends SyntaxStmtNode<ValidGroupStmtNode> {
	
	private final List<SyntaxStmtNode<?>> stmts;
	
	public SyntaxBlockStmtNode(ParserRuleContext ctx, List<SyntaxStmtNode<?>> stmts) {
		super(ctx);
		this.stmts = stmts;
	}
	
	@Override
	public Tree toTree() {
		return Tree.builder("block_stmt")
				.children("stmt", stmts)
				.build();
	}
	
	@Override
	public ValidGroupStmtNode validate(ProblemList problems, Pointer<FunctionState> state) {
		Pointer<FunctionState> blockState = state.copy();
		boolean valid = true;
		List<ValidStmtNode> stmts = new ArrayList<>();
		
		for (SyntaxStmtNode<?> syntaxStmt : this.stmts) {
			ValidStmtNode stmt = syntaxStmt.validate(problems, blockState);
			stmts.add(stmt);
			valid &= (stmt != null);
		}
		
		if (!valid)
			return null;
		
		state.merge(blockState, BranchType.WILL_EXECUTE);
		
		return new ValidGroupStmtNode(this, state.get(), stmts);
	}
	
}
