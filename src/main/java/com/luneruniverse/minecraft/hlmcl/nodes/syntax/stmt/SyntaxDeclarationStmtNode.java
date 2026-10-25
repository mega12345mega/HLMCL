package com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt.ValidDeclarationStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.state.Variable;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxDeclarationStmtNode extends SyntaxStmtNode<ValidDeclarationStmtNode> {
	
	private final Type type;
	private final String name;
	private final SyntaxExprNode<?> value;
	
	public SyntaxDeclarationStmtNode(ParserRuleContext ctx, Type type, String name, SyntaxExprNode<?> value) {
		super(ctx);
		this.type = type;
		this.name = name;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "declaration_stmt:" + type.getTypeString() + ":" + name;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, value.toTree());
	}
	
	@Override
	public ValidDeclarationStmtNode validate(ProblemList problems, Pointer<FunctionState> state) {
		boolean duplicate = state.get().getVariables().has(name);
		if (duplicate)
			problems.addError(getCtx(), "Duplicate local variable");
		
		ValidExprNode<?> value = this.value.validate(problems, state);
		if (value == null)
			return null;
		
		Type valueType = value.getType();
		if (!type.isSuperSetOf(valueType)) {
			problems.addError(this.value.getCtx(), "Doesn't fit into type '" + type.getTypeString() + "': " + valueType.getTypeString());
			return null;
		}
		
		if (duplicate)
			return null;
		
		state.update(FunctionState::updateVariables,
				variables -> variables.add(name, new Variable(getCtx(), type), value.getConstantOrNull()));
		
		return new ValidDeclarationStmtNode(this, state.get(), type, name, value);
	}
	
}
